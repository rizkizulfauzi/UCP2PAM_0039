const { db } = require('../models');

class HewanService {
  /**
   * Cek ternak dengan nama yang sama (tidak membedakan huruf besar/kecil).
   * Dipakai sebelum create/update supaya data tidak dobel.
   */
  static async findByNama(nama, transaction = null, excludeId = null) {
    if (!nama) return null;
    const { Op } = require('sequelize');
    const where = { nama: { [Op.like]: String(nama).trim() } };
    if (excludeId) {
      where.id = { [Op.ne]: excludeId };
    }
    return await db.Hewan.findOne({ where, transaction });
  }

  /** Tanggal lahir tidak boleh melebihi hari ini. */
  static validasiTanggalLahir(tanggal) {
    if (!tanggal) return;
    const tgl = new Date(`${tanggal}T00:00:00`);
    if (isNaN(tgl.getTime())) {
      throw new Error('Format tanggal lahir tidak valid (YYYY-MM-DD)');
    }
    const akhirHariIni = new Date();
    akhirHariIni.setHours(23, 59, 59, 999);
    if (tgl > akhirHariIni) {
      throw new Error('Tanggal lahir tidak boleh melebihi hari ini');
    }
  }

  static async create(payload) {
    const t = await db.sequelize.transaction();
    try {
      this.validasiTanggalLahir(payload.tanggal_lahir);

      const duplikat = await this.findByNama(payload.nama, t);
      if (duplikat) {
        throw new Error(`Ternak dengan nama "${String(payload.nama).trim()}" sudah terdaftar`);
      }

      const hewan = await db.Hewan.create(payload, { transaction: t });
      
      await t.commit();
      return hewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async getAll() {
    return await db.Hewan.findAll({
      order: [['createdAt', 'DESC']]
    });
  }

  static async getById(id, transaction = null) {
    const hewan = await db.Hewan.findByPk(id, { transaction });
    if (!hewan) throw new Error('Hewan tidak ditemukan');
    return hewan;
  }

  static async update(id, payload) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t); 

      if (payload.tanggal_lahir) {
        this.validasiTanggalLahir(payload.tanggal_lahir);
      }

      if (payload.nama) {
        const duplikat = await this.findByNama(payload.nama, t, hewan.id);
        if (duplikat) {
          throw new Error(`Ternak dengan nama "${String(payload.nama).trim()}" sudah terdaftar`);
        }
      }
      
      const updatedHewan = await hewan.update(payload, { transaction: t });

      await t.commit();
      return updatedHewan;
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }

  static async delete(id) {
    const t = await db.sequelize.transaction();
    try {
      const hewan = await this.getById(id, t);
      await hewan.destroy({ transaction: t });
      
      await t.commit();
      return { message: 'Data hewan berhasil dihapus' };
    } catch (error) {
      await t.rollback();
      throw error;
    }
  }
}

module.exports = HewanService;