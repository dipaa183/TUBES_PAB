exports.withImageUrl = (req, row) => ({
  ...row,
  image_url: row.image ? `${req.protocol}://${req.get('host')}/${row.image}` : null,
});