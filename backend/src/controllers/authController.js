
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const db = require('../config/db');
const { ok, fail } = require('../utils/response');
const { publicUser } = require('../utils/user');

const makeToken = (user) =>
  jwt.sign({ id: user.id, role: user.role }, process.env.JWT_SECRET, { expiresIn: '7d' });

exports.register = async (req, res) => {
  try {
    const { name, email, phone, password } = req.body;

    // Validasi input
    if (!name || !email || !password) return fail(res, 'Nama, email, dan password wajib diisi');
    if (!/^\S+@\S+\.\S+$/.test(email)) return fail(res, 'Format email tidak valid');
    if (password.length < 6) return fail(res, 'Password minimal 6 karakter');

    // Cek email sudah dipakai?
    const [exist] = await db.query('SELECT id FROM users WHERE email = ?', [email]);
    if (exist.length > 0) return fail(res, 'Email sudah terdaftar', 409);

    // Hash password lalu simpan (role selalu customer untuk pendaftar baru)
    const hash = await bcrypt.hash(password, 10);
    const [result] = await db.query(
      'INSERT INTO users (name, email, phone, password, role) VALUES (?, ?, ?, ?, "customer")',
      [name, email, phone || null, hash]
    );

    const [rows] = await db.query('SELECT * FROM users WHERE id = ?', [result.insertId]);

    return ok(res, 'Registrasi berhasil', {
      token: makeToken(rows[0]),
      user: publicUser(req, rows[0])
    }, 201);

  } catch (err) {
    return fail(res, 'Terjadi kesalahan server: ' + err.message, 500);
  }
};

exports.login = async (req, res) => {
  try {
    const { email, password } = req.body;

    if (!email || !password) return fail(res, 'Email dan password wajib diisi');

    const [rows] = await db.query('SELECT * FROM users WHERE email = ?', [email]);
    const user = rows[0];

    // Pesan sengaja sama untuk email salah / password salah (keamanan)
    if (!user) return fail(res, 'Email atau password salah', 401);

    const match = await bcrypt.compare(password, user.password);
    if (!match) return fail(res, 'Email atau password salah', 401);

    return ok(res, 'Login berhasil', {
      token: makeToken(user),
      user: publicUser(req, user)
    });

  } catch (err) {
    return fail(res, 'Terjadi kesalahan server: ' + err.message, 500);
  }
};

exports.me = async (req, res) => {
  const [rows] = await db.query('SELECT * FROM users WHERE id = ?', [req.user.id]);

  if (!rows[0]) return fail(res, 'User tidak ditemukan', 404);

  return ok(res, 'Data profil', publicUser(req, rows[0]));
};

exports.logout = (req, res) => ok(res, 'Logout berhasil');