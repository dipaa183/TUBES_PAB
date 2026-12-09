require('dotenv').config();
const bcrypt = require('bcryptjs');
const db = require('./config/db');

(async () => {
  const hash = await bcrypt.hash('admin123', 10);
  await db.query(
    `INSERT IGNORE INTO users (name, email, phone, password, role)
     VALUES ('Pemilik Ikiloh', 'admin@ikiloh.com', '081234567890', ?, 'admin')`,
    [hash]
  );
  console.log('Admin dibuat: admin@ikiloh.com / admin123');
  process.exit();
})();