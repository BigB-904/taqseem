<?php
include "conn.php";
include "send_mail.php";

$email=mysqli_real_escape_string($conn, strtolower(trim($_POST["email"])));

$res=array();

$result=mysqli_query($conn, "SELECT * FROM `users` WHERE `email` = '$email'");
if(!$result || mysqli_num_rows($result)==0)
{
    $res["status"]=1;
    $res["msg"]="Link sent";
    echo json_encode($res);
    exit();
}
$row=mysqli_fetch_array($result);
$id=$row['id'];
$key=bin2hex(random_bytes(16));
$until=time()+3600;

$query="UPDATE `users` SET `reset_key` = '$key', `reset_until` = '$until' WHERE `users`.`id` = $id";
if(mysqli_query($conn, $query))
    {
        $link="http://".$_SERVER['HTTP_HOST']."/taqseem/reset.php?key=".$key;
        $html="<div style='font-family:Arial,sans-serif;font-size:15px;color:#1f2933'>";
        $html=$html."<p>Assalam-o-Alaikum ".htmlspecialchars($row['name']).",</p>";
        $html=$html."<p>Someone asked to reset your Taqseem password. Tap the button to choose a new one. The link works for one hour.</p>";
        $html=$html."<p dir='rtl'>تقسیم کا پاس ورڈ بدلنے کی درخواست آئی ہے۔ نیا پاس ورڈ چننے کے لیے بٹن دبائیں۔ یہ لنک ایک گھنٹے تک کام کرے گا۔</p>";
        $html=$html."<p><a href='".$link."' style='background:#0F7A5A;color:#ffffff;padding:12px 20px;border-radius:10px;text-decoration:none;display:inline-block'>Set a new password</a></p>";
        $html=$html."<p style='color:#6b7280'>Open it on a phone or computer connected to the same Wi-Fi as the Taqseem server. If you did not ask for this, ignore this email.</p>";
        $html=$html."</div>";

        if(send_mail($row['email'], "Reset your Taqseem password", $html))
        {
            $res["status"]=1;
            $res["msg"]="Link sent";
        }
        else
        {
            $res["status"]=0;
            $res["msg"]="Failed to send email";
        }
    }
    else{
        $res["status"]=0;
        $res["msg"]="Failed to send email";
    }

    echo json_encode($res);

?>
