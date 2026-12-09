const router = require('express').Router();
const ctrl = require('../controllers/adminController');
const { verifyToken, requireRole } = require('../middleware/auth');

router.use(verifyToken, requireRole('admin')); // semua endpoint di sini khusus admin

router.get('/dashboard', ctrl.dashboard);
router.get('/reports', ctrl.reports);

module.exports = router;