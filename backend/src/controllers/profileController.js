const fs = require('fs');
const path = require('path');
const db = require('../config/db');
const { ok, fail } = require('../utils/response');
const { publicUser } = require('../utils/user');

// PUT /api/profile
exports.update = async (req, res) => {
  const { name, phone } = req.body;
  if (!name || !name.trim()) return fail(res, 'Nama wajib diisi');
  await db.query('UPDATE users SET name = ?, phone = ? WHERE id = ?', [name.trim(), phone || null, req.user.id]);
  const [rows] = await db.query('SELECT * FROM users WHERE id = ?', [req.user.id]);
  return ok(res, 'Profil berhasil diperbarui', publicUser(req, rows[0]));
};

// POST /api/profile/photo  (multipart: field "photo")
exports.uploadPhoto = async (req, res) => {
  if (!req.file) return fail(res, 'Foto wajib diunggah');
  const [rows] = await db.query('SELECT photo FROM users WHERE id = ?', [req.user.id]);
  if (rows[0]?.photo) fs.unlink(path.join(__dirname, '../../', rows[0].photo), () => {});

  await db.query('UPDATE users SET photo = ? WHERE id = ?', [`uploads/${req.file.filename}`, req.user.id]);
  const [u] = await db.query('SELECT * FROM users WHERE id = ?', [req.user.id]);
  return ok(res, 'Foto profil berhasil diperbarui', publicUser(req, u[0]));
};