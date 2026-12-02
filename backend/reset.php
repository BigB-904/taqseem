<?php
include "conn.php";

$key=mysqli_real_escape_string($conn, $_REQUEST['key']);
$now=time();
$message="";
$done=false;

$result=mysqli_query($conn, "SELECT * FROM `users` WHERE `reset_key` = '$key' AND `reset_key` <> '' AND `reset_until` >= $now");
$valid=$result && mysqli_num_rows($result)>0;

if($valid && $_SERVER['REQUEST_METHOD']=="POST")
{
    $password=$_POST['password'];
    $confirm=$_POST['confirm'];
    if(strlen($password)<8)
    {
        $message="Use at least 8 characters. · کم از کم 8 حروف لکھیں۔";
    }
    else if($password!=$confirm)
    {
        $message="The two passwords do not match. · دونوں پاس ورڈ ایک جیسے نہیں ہیں۔";
    }
    else
    {
        $hash=password_hash($password, PASSWORD_DEFAULT);
        $query="UPDATE `users` SET `password` = '$hash', `reset_key` = '', `reset_until` = '0' WHERE `users`.`reset_key` = '$key'";
        if(mysqli_query($conn, $query))
        {
            $done=true;
        }
        else
        {
            $message="Could not save. Please try again. · محفوظ نہیں ہو سکا۔ دوبارہ کوشش کریں۔";
        }
    }
}
?>
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Taqseem</title>
<style>
body{font-family:Arial,sans-serif;background:#f4f6f5;color:#1f2933;margin:0;padding:24px}
.card{max-width:420px;margin:24px auto;background:#ffffff;border-radius:16px;padding:24px}
h1{font-size:22px;margin:0 0 8px 0;color:#0F7A5A}
input{width:100%;box-sizing:border-box;padding:14px;margin-top:12px;border:1px solid #d1d5db;border-radius:12px;font-size:16px}
button{width:100%;margin-top:18px;padding:14px;border:0;border-radius:12px;background:#0F7A5A;color:#ffffff;font-size:16px}
.error{color:#b42318;margin-top:12px}
.muted{color:#6b7280}
</style>
</head>
<body>
<div class="card">
<h1>Taqseem</h1>
<?php if($done) { ?>
<p>Your password is changed. You can now log in on the app.</p>
<p dir="rtl">آپ کا پاس ورڈ بدل گیا ہے۔ اب ایپ میں لاگ اِن کریں۔</p>
<?php } else if(!$valid) { ?>
<p>This link has expired or was already used. Ask for a new one from the app.</p>
<p dir="rtl">یہ لنک ختم ہو چکا ہے یا پہلے استعمال ہو چکا ہے۔ ایپ سے نیا لنک منگوائیں۔</p>
<?php } else { ?>
<p class="muted">Choose a new password · نیا پاس ورڈ چنیں</p>
<form method="post">
<input type="hidden" name="key" value="<?php echo htmlspecialchars($key); ?>">
<input type="password" name="password" placeholder="New password · نیا پاس ورڈ" required>
<input type="password" name="confirm" placeholder="Type it again · دوبارہ لکھیں" required>
<?php if($message!="") { ?>
<p class="error"><?php echo $message; ?></p>
<?php } ?>
<button type="submit">Save password · محفوظ کریں</button>
</form>
<?php } ?>
</div>
</body>
</html>
