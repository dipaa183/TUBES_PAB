const router = require('express').Router();
const ctrl = require('../controllers/menuController');
const upload = require('../middleware/upload');
const { verifyToken, requireRole } = require('../middleware/auth');

router.get('/', verifyToken, ctrl.list);
router.get('/:id', verifyToken, ctrl.detail);
router.post('/', verifyToken, requireRole('admin'), upload.single('image'), ctrl.create);
router.put('/:id', verifyToken, requireRole('admin'), upload.single('image'), ctrl.update);
router.delete('/:id', verifyToken, requireRole('admin'), ctrl.remove);

module.exports = router;