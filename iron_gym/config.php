<?php
// Database settings. Keep this file on the server; never put credentials in JavaScript.
return [
    'db_host' => '127.0.0.1',
    'db_name' => 'iron_gym',
    'db_user' => 'root',
    'db_pass' => '', // Set your MySQL password here if you have one.
    // Demo admin password: ChangeMe123!  (change it before deploying)
    // Replace this with the output of: php -r "echo password_hash('YOUR-STRONG-PASSWORD', PASSWORD_DEFAULT), PHP_EOL;"
'admin_password_hash' => '$2y$10$C9TeSyvj2DQZxCqR1kFucO0QgCgWyIH2aQ8oWSlaYFKTlXawgS4hW',
];
