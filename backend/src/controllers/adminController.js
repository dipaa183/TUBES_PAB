const db = require('../config/db');
const { ok, fail } = require('../utils/response');

// Format tanggal lokal -> "2026-12-09" (tanpa efek zona waktu UTC)
const fmt = (d) =>
  `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;

// Tanggal "n hari yang lalu"
const daysAgo = (n) => {
  const d = new Date();
  d.setDate(d.getDate() - n);
  return d;
};

// Isi hari yang kosong dengan 0 supaya grafik tidak bolong
const fillDays = (rows, from, to) => {
  const map = {};
  rows.forEach((r) => { map[r.date] = r; });
  const result = [];
  for (let d = new Date(from); fmt(d) <= fmt(to); d.setDate(d.getDate() + 1)) {
    const key = fmt(d);
    result.push({
      date: key,
      total: map[key] ? Number(map[key].total) : 0,
      orders: map[key] ? Number(map[key].orders) : 0,
    });
  }
  return result;
};

// GET /api/admin/dashboard
exports.dashboard = async (req, res) => {
  try {
    // 1) Ringkasan hari ini
    const [today] = await db.query(
      `SELECT COUNT(*) AS orders_today, COALESCE(SUM(total), 0) AS revenue_today
       FROM orders
       WHERE DATE(created_at) = CURDATE() AND status <> 'dibatalkan'`);

    // 2) Pesanan yang menunggu konfirmasi
    const [pending] = await db.query(`SELECT COUNT(*) AS c FROM orders WHERE status = 'menunggu'`);

    // 3) Menu terlaris 30 hari terakhir
    const [best] = await db.query(
      `SELECT oi.menu_name, SUM(oi.qty) AS qty
       FROM order_items oi JOIN orders o ON o.id = oi.order_id
       WHERE o.status <> 'dibatalkan' AND o.created_at >= CURDATE() - INTERVAL 29 DAY
       GROUP BY oi.menu_name ORDER BY qty DESC LIMIT 1`);

    // 4) Penjualan 7 hari terakhir (untuk grafik)
    const [weekly] = await db.query(
      `SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS date,
              SUM(total) AS total, COUNT(*) AS orders
       FROM orders
       WHERE created_at >= CURDATE() - INTERVAL 6 DAY AND status <> 'dibatalkan'
       GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d')`);

    // 5) 5 pesanan terbaru
    const [recent] = await db.query(
      `SELECT o.id, o.order_code, o.status, o.total, o.created_at, u.name AS customer_name
       FROM orders o JOIN users u ON u.id = o.user_id
       ORDER BY o.id DESC LIMIT 5`);

    return ok(res, 'Data dashboard', {
      orders_today: Number(today[0].orders_today),
      revenue_today: Number(today[0].revenue_today),
      pending_orders: Number(pending[0].c),
      best_seller: best[0] ? { menu_name: best[0].menu_name, qty: Number(best[0].qty) } : null,
      weekly_sales: fillDays(weekly, daysAgo(6), new Date()),
      recent_orders: recent,
    });
  } catch (err) {
    return fail(res, err.message, 500);
  }
};

// GET /api/admin/reports?range=7  atau  ?from=2026-12-01&to=2026-12-09
exports.reports = async (req, res) => {
  try {
    const dateRe = /^\d{4}-\d{2}-\d{2}$/;
    let from, to;

    if (req.query.from && req.query.to) {
      if (!dateRe.test(req.query.from) || !dateRe.test(req.query.to))
        return fail(res, 'Format tanggal harus YYYY-MM-DD');
      if (req.query.from > req.query.to) return fail(res, 'Tanggal awal tidak boleh melebihi tanggal akhir');
      from = new Date(req.query.from + 'T00:00:00');
      to = new Date(req.query.to + 'T00:00:00');
    } else {
      const range = Number(req.query.range) || 7;   // 1 = hari ini, 7, 30
      if (![1, 7, 30].includes(range)) return fail(res, 'range harus 1, 7, atau 30');
      from = daysAgo(range - 1);
      to = new Date();
    }
    const f = fmt(from), t = fmt(to);

    // Ringkasan
    const [sum] = await db.query(
      `SELECT COUNT(*) AS total_orders, COALESCE(SUM(total), 0) AS total_revenue
       FROM orders WHERE DATE(created_at) BETWEEN ? AND ? AND status <> 'dibatalkan'`, [f, t]);
    const totalOrders = Number(sum[0].total_orders);
    const totalRevenue = Number(sum[0].total_revenue);

    // Per hari
    const [daily] = await db.query(
      `SELECT DATE_FORMAT(created_at, '%Y-%m-%d') AS date, SUM(total) AS total, COUNT(*) AS orders
       FROM orders WHERE DATE(created_at) BETWEEN ? AND ? AND status <> 'dibatalkan'
       GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d')`, [f, t]);

    // Menu terlaris
    const [top] = await db.query(
      `SELECT oi.menu_name, SUM(oi.qty) AS qty, SUM(oi.subtotal) AS revenue
       FROM order_items oi JOIN orders o ON o.id = oi.order_id
       WHERE DATE(o.created_at) BETWEEN ? AND ? AND o.status <> 'dibatalkan'
       GROUP BY oi.menu_name ORDER BY qty DESC LIMIT 5`, [f, t]);

    return ok(res, 'Laporan penjualan', {
      from: f,
      to: t,
      total_revenue: totalRevenue,
      total_orders: totalOrders,
      average_order: totalOrders > 0 ? Math.round(totalRevenue / totalOrders) : 0,
      daily: fillDays(daily, from, to),
      top_menus: top.map((m) => ({ menu_name: m.menu_name, qty: Number(m.qty), revenue: Number(m.revenue) })),
    });
  } catch (err) {
    return fail(res, err.message, 500);
  }
};