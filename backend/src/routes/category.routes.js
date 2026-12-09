const router = require('express').Router();
const { verifyToken } = require('../middleware/auth');
router.get('/', verifyToken, require('../controllers/categoryController').list);
module.exports = router;