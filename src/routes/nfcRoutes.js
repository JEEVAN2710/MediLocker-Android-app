const express = require('express');
const router = express.Router();
const nfcController = require('../controllers/nfcController');

// The user specified GET /get-write-key in the instructions
router.get('/get-write-key', nfcController.getWriteKey);
// Adding POST as well since the Android app code uses @POST
router.post('/get-write-key', nfcController.getWriteKey);

module.exports = router;
