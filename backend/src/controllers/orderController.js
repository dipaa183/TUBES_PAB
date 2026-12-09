const fs = require('fs');
const path = require('path');
const db = require('../config/db');
const { ok, fail } = require('../utils/response');

// Alur status yang diperbolehkan
const NEXT_STATUS = {
  menunggu: ['diproses', 'dibatalkan'],
  diproses: ['siap', 'dibatalkan'],
  siap: ['selesai'],
  selesai: [],
  dibatalkan: [],
};

const removeFile = (relPath) => {
  if (relPath) fs.unlink(path.join(__dirname, '../../', relPath), () => {});
};

// Ambil 1 pesanan lengkap (header + item + topping)
async function loadOrder(req, id) {
  const [o] = await db.query(
    `SELECT o.*, u.name AS customer_name, u.phone AS customer_phone
     FROM orders o JOIN users u ON u.id = o.user_id WHERE o.id = ?`, [id]);
  if (!o[0]) return null;

  const [items] = await db.query('SELECT * FROM order_items WHERE order_id = ?', [id]);
  const [tops] = await db.query(
    `SELECT t.* FROM order_item_toppings t
     JOIN order_items i ON i.id = t.order_item_id WHERE i.order_id = ?`, [id]);
  items.forEach((i) => { i.toppings = tops.filter((t) => t.order_item_id === i.id); });

  const proof = o[0].payment_proof;
  return {
    ...o[0],
    payment_proof_url: proof ? `${req.protocol}://${req.get('host')}/${proof}` : null,
    items,
  };
}

// POST /api/orders  (customer)
exports.create = async (req, res) => {
  const { order_type, note, items } = req.body;

  // ---- Validasi ----
  if (!['dine_in', 'take_away'].includes(order_type))
    return fail(res, 'Jenis pesanan harus dine_in atau take_away');
  if (!Array.isArray(items) || items.length === 0)
    return fail(res, 'Pesanan minimal berisi 1 item');

  const conn = await db.getConnection();
  try {
    await conn.beginTransaction();

    let total = 0;
    const prepared = [];

    // ---- Hitung harga dari database ----
    for (const it of items) {
      const qty = Number(it.qty);
      if (!Number.isInteger(qty) || qty < 1 || qty > 99) throw new Error('Jumlah (qty) harus 1 sampai 99');

      const [m] = await conn.query('SELECT * FROM menus WHERE id = ?', [it.menu_id]);
      if (!m[0]) throw new Error(`Menu id ${it.menu_id} tidak ditemukan`);
      if (!m[0].is_available) throw new Error(`${m[0].name} sedang habis`);

      const topIds = [...new Set(it.topping_ids || [])]; // buang duplikat
      let toppings = [];
      if (topIds.length > 0) {
        const [t] = await conn.query('SELECT * FROM toppings WHERE id IN (?) AND is_available = 1', [topIds]);
        if (t.length !== topIds.length) throw new Error('Ada topping yang tidak valid atau habis');
        toppings = t;
      }

      const toppingSum = toppings.reduce((s, t) => s + t.price, 0);
      const subtotal = (m[0].price + toppingSum) * qty;
      total += subtotal;
      prepared.push({ menu: m[0], qty, subtotal, toppings });
    }

    // ---- Simpan pesanan ----
    const [o] = await conn.query(
      'INSERT INTO orders (order_code, user_id, order_type, total, note) VALUES (?, ?, ?, ?, ?)',
      [`TMP${Date.now()}`, req.user.id, order_type, total, note || null]);
    const orderId = o.insertId;
    const code = `IKL-${String(orderId).padStart(4, '0')}`;
    await conn.query('UPDATE orders SET order_code = ? WHERE id = ?', [code, orderId]);

    for (const p of prepared) {
      const [oi] = await conn.query(
        `INSERT INTO order_items (order_id, menu_id, menu_name, qty, unit_price, subtotal)
         VALUES (?, ?, ?, ?, ?, ?)`,
        [orderId, p.menu.id, p.menu.name, p.qty, p.menu.price, p.subtotal]);
      for (const t of p.toppings) {
        await conn.query(
          `INSERT INTO order_item_toppings (order_item_id, topping_id, topping_name, price)
           VALUES (?, ?, ?, ?)`, [oi.insertId, t.id, t.name, t.price]);
      }
    }

    await conn.commit();
    return ok(res, 'Pesanan berhasil dibuat', await loadOrder(req, orderId), 201);
  } catch (err) {
    await conn.rollback();                 // batalkan semua jika ada yang gagal
    return fail(res, err.message, 400);
  } finally {
    conn.release();
  }
};

// GET /api/orders?status=&search=   (customer: miliknya, admin: semua)
exports.list = async (req, res) => {
  try {
    const { status, search } = req.query;
    let sql = `SELECT o.id, o.order_code, o.order_type, o.status, o.total, o.created_at,
                      u.name AS customer_name,
                      (SELECT COALESCE(SUM(qty),0) FROM order_items WHERE order_id = o.id) AS item_count
               FROM orders o JOIN users u ON u.id = o.user_id WHERE 1=1`;
    const params = [];
    if (req.user.role !== 'admin') { sql += ' AND o.user_id = ?'; params.push(req.user.id); }
    if (status) { sql += ' AND o.status = ?'; params.push(status); }
    if (search) {
      sql += ' AND (o.order_code LIKE ? OR u.name LIKE ?)';
      params.push(`%${search}%`, `%${search}%`);
    }
    sql += ' ORDER BY o.id DESC';
    const [rows] = await db.query(sql, params);
    return ok(res, 'Daftar pesanan', rows);
  } catch (err) {
    return fail(res, err.message, 500);
  }
};

// GET /api/orders/:id
exports.detail = async (req, res) => {
  const order = await loadOrder(req, req.params.id);
  if (!order) return fail(res, 'Pesanan tidak ditemukan', 404);
  if (req.user.role !== 'admin' && order.user_id !== req.user.id) return fail(res, 'Akses ditolak', 403);
  return ok(res, 'Detail pesanan', order);
};

// PATCH /api/orders/:id/status  (admin)
exports.updateStatus = async (req, res) => {
  const { status } = req.body;
  const [rows] = await db.query('SELECT * FROM orders WHERE id = ?', [req.params.id]);
  const order = rows[0];
  if (!order) return fail(res, 'Pesanan tidak ditemukan', 404);

  if (!NEXT_STATUS[order.status].includes(status))
    return fail(res, `Status tidak bisa diubah dari "${order.status}" ke "${status}"`);

  await db.query('UPDATE orders SET status = ? WHERE id = ?', [status, order.id]);
  return ok(res, 'Status pesanan diperbarui', await loadOrder(req, order.id));
};

// PATCH /api/orders/:id/cancel  (customer, hanya saat masih "menunggu")
exports.cancel = async (req, res) => {
  const [rows] = await db.query('SELECT * FROM orders WHERE id = ?', [req.params.id]);
  const order = rows[0];
  if (!order) return fail(res, 'Pesanan tidak ditemukan', 404);
  if (order.user_id !== req.user.id) return fail(res, 'Akses ditolak', 403);
  if (order.status !== 'menunggu') return fail(res, 'Pesanan yang sudah diproses tidak bisa dibatalkan');

  await db.query('UPDATE orders SET status = "dibatalkan" WHERE id = ?', [order.id]);
  return ok(res, 'Pesanan dibatalkan', await loadOrder(req, order.id));
};

// POST /api/orders/:id/payment-proof  (customer, multipart: field "proof")
exports.uploadProof = async (req, res) => {
  const discard = () => req.file && removeFile(`uploads/${req.file.filename}`);

  const [rows] = await db.query('SELECT * FROM orders WHERE id = ?', [req.params.id]);
  const order = rows[0];
  if (!order) { discard(); return fail(res, 'Pesanan tidak ditemukan', 404); }
  if (order.user_id !== req.user.id) { discard(); return fail(res, 'Akses ditolak', 403); }
  if (!req.file) return fail(res, 'Gambar bukti pembayaran wajib diunggah');
  if (['selesai', 'dibatalkan'].includes(order.status)) {
    discard();
    return fail(res, 'Pesanan sudah selesai atau dibatalkan');
  }

  removeFile(order.payment_proof);
  await db.query('UPDATE orders SET payment_proof = ? WHERE id = ?', [`uploads/${req.file.filename}`, order.id]);
  return ok(res, 'Bukti pembayaran berhasil diunggah', await loadOrder(req, order.id));
};