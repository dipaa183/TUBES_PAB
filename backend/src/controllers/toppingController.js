const db = require('../config/db');
const { ok, fail } = require('../utils/response');

exports.list = async (req, res) => {
  const [rows] = await db.query('SELECT * FROM toppings ORDER BY id');
  return ok(res, 'Daftar topping', rows);
};

exports.create = async (req, res) => {
  const { name, price } = req.body;
  if (!name || price === undefined) return fail(res, 'Nama dan harga wajib diisi');
  if (isNaN(price) || Number(price) < 0) return fail(res, 'Harga tidak valid');
  const [result] = await db.query('INSERT INTO toppings (name, price) VALUES (?, ?)', [name, price]);
  const [rows] = await db.query('SELECT * FROM toppings WHERE id = ?', [result.insertId]);
  return ok(res, 'Topping berhasil ditambahkan', rows[0], 201);
};

exports.update = async (req, res) => {
  const [found] = await db.query('SELECT * FROM toppings WHERE id = ?', [req.params.id]);
  if (!found[0]) return fail(res, 'Topping tidak ditemukan', 404);
  const b = req.body;
  await db.query('UPDATE toppings SET name=?, price=?, is_available=? WHERE id=?', [
    b.name ?? found[0].name,
    b.price ?? found[0].price,
    b.is_available !== undefined ? (b.is_available === true || b.is_available === 'true' || b.is_available === 1 ? 1 : 0) : found[0].is_available,
    req.params.id,
  ]);
  const [rows] = await db.query('SELECT * FROM toppings WHERE id = ?', [req.params.id]);
  return ok(res, 'Topping berhasil diperbarui', rows[0]);
};

exports.remove = async (req, res) => {
  try {
    const [r] = await db.query('DELETE FROM toppings WHERE id = ?', [req.params.id]);
    if (r.affectedRows === 0) return fail(res, 'Topping tidak ditemukan', 404);
    return ok(res, 'Topping berhasil dihapus');
  } catch (err) {
    if (err.code === 'ER_ROW_IS_REFERENCED_2')
      return fail(res, 'Topping sudah pernah dipesan, nonaktifkan saja', 409);
    return fail(res, err.message, 500);
  }
};