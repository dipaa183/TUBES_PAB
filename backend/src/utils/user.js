exports.publicUser = (req, u) => ({
  id: u.id,
  name: u.name,
  email: u.email,
  phone: u.phone,
  role: u.role,
  photo: u.photo,
  photo_url: u.photo ? `${req.protocol}://${req.get('host')}/${u.photo}` : null,
});