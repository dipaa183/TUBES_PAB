const db = require('../config/db');
const { ok } = require('../utils/response');

exports.list = async (req, res) => {
  const [rows] = await db.query('SELECT * FROM categories ORDER BY id');
  return ok(res, 'Daftar kategori', rows);
};