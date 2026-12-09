const jwt = require('jsonwebtoken');
const { fail } = require('../utils/response');

// Penjaga 1: pastikan ada token valid
exports.verifyToken = (req, res, next) => {
  const header = req.headers.authorization || '';
  const token = header.startsWith('Bearer ') ? header.slice(7) : null;
  if (!token) return fail(res, 'Token tidak ditemukan, silakan login', 401);

  try {
    req.user = jwt.verify(token, process.env.JWT_SECRET); // isi: { id, role }
    next();
  } catch (e) {
    return fail(res, 'Token tidak valid atau kedaluwarsa', 401);
  }
};

// Penjaga 2: hanya peran tertentu
exports.requireRole = (role) => (req, res, next) => {
  if (req.user.role !== role) return fail(res, 'Akses ditolak', 403);
  next();
};