require('dotenv').config();
const express = require('express');
const cors = require('cors');
const path = require('path');
const db = require('./config/db');

const app = express();

app.use(cors());
app.use(express.json());
app.use('/uploads', express.static(path.join(__dirname, '../uploads')));
app.use('/api/auth', require('./routes/auth.routes'));
app.use('/api/categories', require('./routes/category.routes'));
app.use('/api/menus', require('./routes/menu.routes'));
app.use('/api/toppings', require('./routes/topping.routes'));
app.use('/api/orders', require('./routes/order.routes'));
app.use('/api/profile', require('./routes/profile.routes'));
app.use('/api/admin', require('./routes/admin.routes'));

app.get('/', (req, res) => {
  res.json({ success: true, message: 'API Ikiloh berjalan', data: null });
});

app.get('/api/health', async (req, res) => {
  try {
    await db.query('SELECT 1');
    res.json({ success: true, message: 'Database terhubung', data: null });
  } catch (err) {
    res.status(500).json({ success: false, message: err.message, data: null });
  }
});

const multer = require('multer');
const { fail } = require('./utils/response');

app.use((err, req, res, next) => {
  if (err instanceof multer.MulterError) {
    const msg = err.code === 'LIMIT_FILE_SIZE' ? 'Ukuran gambar maksimal 2 MB' : err.message;
    return fail(res, msg, 400);
  }
  return fail(res, err.message || 'Terjadi kesalahan server', 500);
});

const PORT = process.env.PORT || 3000;
app.listen(PORT, '0.0.0.0', () => console.log(`Server jalan di port ${PORT}`));