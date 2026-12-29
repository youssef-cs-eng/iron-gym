<?php
declare(strict_types=1);
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
function reply(int $status, array $data): never {
    http_response_code($status);
    echo json_encode($data, JSON_UNESCAPED_UNICODE);
    exit;
}
if ($_SERVER['REQUEST_METHOD'] !== 'POST') reply(405, ['success' => false, 'message' => 'Method not allowed']);
$config = require __DIR__ . '/../config.php';
try {
    $pdo = new PDO(
        "mysql:host={$config['db_host']};dbname={$config['db_name']};charset=utf8mb4",
        $config['db_user'], $config['db_pass'],
        [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION, PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC]
    );
    $name = trim((string)($_POST['fullName'] ?? ''));
    $phone = trim((string)($_POST['phone'] ?? ''));
    $email = trim((string)($_POST['email'] ?? ''));
    $plan = trim((string)($_POST['plan'] ?? ''));
    $goal = trim((string)($_POST['goal'] ?? ''));
    $message = trim((string)($_POST['message'] ?? ''));
    if ($name === '' || mb_strlen($name) > 150 || $phone === '' || !preg_match('/^[0-9+()\s.-]{7,30}$/u', $phone)) {
        reply(422, ['success' => false, 'message' => 'Invalid name or phone']);
    }
    if ($email !== '' && (!filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($email) > 190)) {
        reply(422, ['success' => false, 'message' => 'Invalid email']);
    }
    if ($plan === '' || mb_strlen($plan) > 100 || $goal === '' || mb_strlen($goal) > 100 || mb_strlen($message) > 3000) {
        reply(422, ['success' => false, 'message' => 'Invalid form data']);
    }
    $stmt = $pdo->prepare('INSERT INTO registrations (full_name, phone, email, plan, goal, message) VALUES (?, ?, ?, ?, ?, ?)');
    $stmt->execute([$name, $phone, $email !== '' ? $email : null, $plan, $goal, $message !== '' ? $message : null]);
    reply(201, ['success' => true]);
} catch (Throwable $e) {
    error_log('IRON GYM registration error: ' . $e->getMessage());
    reply(500, ['success' => false, 'message' => 'Server error']);
}