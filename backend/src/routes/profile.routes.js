const router = require('express').Router();
const ctrl = require('../controllers/profileController');
const upload = require('../middleware/upload');
const { verifyToken } = require('../middleware/auth');

router.use(verifyToken);
router.put('/', ctrl.update);
router.post('/photo', upload.single('photo'), ctrl.uploadPhoto);

module.exports = router;