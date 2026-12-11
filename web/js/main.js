// Ch\u1ec9 c\u00f3 t\u01b0\u01a1ng t\u00e1c giao di\u1ec7n. G\u1eafn backend th\u00ec s\u1eeda/ th\u00eam \u1edf \u0111\u00e2y.
document.querySelectorAll('.product__like').forEach(function (btn) {
  btn.addEventListener('click', function () {
    btn.setAttribute('aria-pressed', btn.getAttribute('aria-pressed') !== 'true');
  });
});

var menuBtn = document.querySelector('.menu-toggle');
menuBtn.addEventListener('click', function () {
  var open = document.querySelector('.nav').classList.toggle('is-open');
  menuBtn.setAttribute('aria-expanded', open);
});

document.getElementById('subscribe').addEventListener('submit', function (e) {
  e.preventDefault(); // b\u1ecf d\u00f2ng n\u00e0y khi \u0111\u00e3 c\u00f3 backend x\u1eed l\u00fd
  e.target.reset();
  document.getElementById('subscribe-msg').textContent = 'C\u1ea3m \u01a1n b\u1ea1n \u0111\u00e3 \u0111\u0103ng k\u00fd!';
});
