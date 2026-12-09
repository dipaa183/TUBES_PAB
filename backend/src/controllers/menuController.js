const fs = require('fs');
const path = require('path');
const db = require('../config/db');
const { ok, fail } = require('../utils/response');
const { withImageUrl } = require('../utils/url');

const BASE_SQL = `SELECT m.*, c.name AS category_name
                  FROM menus m JOIN categories c ON c.id = m.category_id`;

const removeFile = (relPath) => {
  if (!relPath) return;
  fs.unlink(path.join(__dirname, '../../', relPath), () => {}); // abaikan jika file tidak ada
};

// GET /api/menus?search=&category=
exports.list = async (req, res) => {
  try {
    const { search, category } = req.query;
    let sql = BASE_SQL + ' WHERE 1=1';
    const params = [];
    if (search)   { sql += ' AND m.name LIKE ?';      params.push(`%${search}%`); }
    if (category) { sql += ' AND m.category_id = ?';  params.push(category); }
    sql += ' ORDER BY m.id';

    const [rows] = await db.query(sql, params);
    return ok(res, 'Daftar menu', rows.map((r) => withImageUrl(req, r)));
  } catch (err) {
    return fail(res, err.message, 500);
  }
};

// GET /api/menus/:id
exports.detail = async (req, res) => {
  const [rows] = await db.query(BASE_SQL + ' WHERE m.id = ?', [req.params.id]);
  if (!rows[0]) return fail(res, 'Menu tidak ditemukan', 404);
  return ok(res, 'Detail menu', withImageUrl(req, rows[0]));
};

// POST /api/menus  (admin, multipart/form-data)
exports.create = async (req, res) => {
  try {
    const { category_id, name, description, price } = req.body;
    if (!name || !category_id || !price) return fail(res, 'Nama, kategori, dan harga wajib diisi');
    if (isNaN(price) || Number(price) <= 0) return fail(res, 'Harga harus berupa angka lebih dari 0');

    const image = req.file ? `uploads/${req.file.filename}` : null;
    const [result] = await db.query(
      'INSERT INTO menus (category_id, name, description, price, image) VALUES (?, ?, ?, ?, ?)',
      [category_id, name, description || null, price, image]
    );
    const [rows] = await db.query(BASE_SQL + ' WHERE m.id = ?', [result.insertId]);
    return ok(res, 'Menu berhasil ditambahkan', withImageUrl(req, rows[0]), 201);
  } catch (err) {
    if (err.code === 'ER_NO_REFERENCED_ROW_2') return fail(res, 'Kategori tidak valid');
    return fail(res, err.message, 500);
  }
};

// PUT /api/menus/:id  (admin, multipart/form-data)
exports.update = async (req, res) => {
  try {
    const [found] = await db.query('SELECT * FROM menus WHERE id = ?', [req.params.id]);
    const old = found[0];
    if (!old) return fail(res, 'Menu tidak ditemukan', 404);

    const b = req.body;
    const price = b.price ?? old.price;
    if (isNaN(price) || Number(price) <= 0) return fail(res, 'Harga harus berupa angka lebih dari 0');

    let available = old.is_available;
    if (b.is_available !== undefined) available = b.is_available === 'true' || b.is_available === '1' ? 1 : 0;

    let image = old.image;
    if (req.file) { image = `uploads/${req.file.filename}`; removeFile(old.image); }

    await db.query(
      `UPDATE menus SET category_id=?, name=?, description=?, price=?, image=?, is_available=? WHERE id=?`,
      [b.category_id ?? old.category_id, b.name ?? old.name, b.description ?? old.description,
       price, image, available, req.params.id]
    );
    const [rows] = await db.query(BASE_SQL + ' WHERE m.id = ?', [req.params.id]);
    return ok(res, 'Menu berhasil diperbarui', withImageUrl(req, rows[0]));
  } catch (err) {
    return fail(res, err.message, 500);
  }
};

// DELETE /api/menus/:id  (admin)
exports.remove = async (req, res) => {
  try {
    const [found] = await db.query('SELECT * FROM menus WHERE id = ?', [req.params.id]);
    if (!found[0]) return fail(res, 'Menu tidak ditemukan', 404);

    await db.query('DELETE FROM menus WHERE id = ?', [req.params.id]);
    removeFile(found[0].image);
    return ok(res, 'Menu berhasil dihapus');
  } catch (err) {
    if (err.code === 'ER_ROW_IS_REFERENCED_2')
      return fail(res, 'Menu sudah pernah dipesan, nonaktifkan saja (jangan dihapus)', 409);
    return fail(res, err.message, 500);
  }
};