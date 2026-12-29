<?php
require __DIR__ . '/_auth.php';
if (!empty($_SESSION['iron_gym_admin'])) { header('Location: index.php'); exit; }
$error = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!hash_equals(csrf_token(), (string)($_POST['csrf'] ?? ''))) { $error = 'طلب غير صالح، حاول مرة أخرى.'; }
    elseif ($config['admin_password_hash'] === 'REPLACE_WITH_A_PASSWORD_HASH' || !password_verify((string)($_POST['password'] ?? ''), $config['admin_password_hash'])) { $error = 'كلمة المرور غير صحيحة أو لم يتم إعدادها.'; }
    else { session_regenerate_id(true); $_SESSION['iron_gym_admin'] = true; header('Location: index.php'); exit; }
}
?>
<!doctype html><html lang="ar" dir="rtl"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>دخول الإدارة | IRON GYM</title><link rel="stylesheet" href="../style.css"><style>body{min-height:100vh;display:grid;place-items:center;background:#080e19}.panel{width:min(92%,440px);padding:30px;background:#111c2c;border:1px solid #263b53;border-radius:18px}.panel input{width:100%;padding:13px;margin:12px 0 18px;border-radius:8px}.error{color:#ff8585}</style></head><body><main class="panel"><h1>لوحة إدارة IRON GYM</h1><p>سجّل الدخول لعرض طلبات الاشتراك.</p><?php if($error): ?><p class="error"><?=h($error)?></p><?php endif; ?><form method="post"><input type="hidden" name="csrf" value="<?=h(csrf_token())?>"><label for="password">كلمة المرور</label><input id="password" type="password" name="password" required autocomplete="current-password"><button class="btn btn-primary" type="submit">دخول</button></form></main></body></html>
