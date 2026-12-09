const router = require('express').Router();
const ctrl = require('../controllers/orderController');
const upload = require('../middleware/upload');
const { verifyToken, requireRole } = require('../middleware/auth');

router.use(verifyToken); // semua endpoint pesanan wajib login

router.post('/', requireRole('customer'), ctrl.create);
router.get('/', ctrl.list);
router.get('/:id', ctrl.detail);
router.patch('/:id/status', requireRole('admin'), ctrl.updateStatus);
router.patch('/:id/cancel', requireRole('customer'), ctrl.cancel);
router.post('/:id/payment-proof', requireRole('customer'), upload.single('proof'), ctrl.uploadProof);

module.exports = router;