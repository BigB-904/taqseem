<?php
function smtp_read($socket)
{
    $data="";
    while($line=fgets($socket,515))
    {
        $data=$data.$line;
        if(substr($line,3,1)==" ")
        {
            break;
        }
    }
    return $data;
}

function smtp_send($socket,$text)
{
    fwrite($socket,$text."\r\n");
    return smtp_read($socket);
}

function smtp_login()
{
    include __DIR__."/mail.php";
    if(!isset($mail_user) || $mail_user=="" || $mail_pass=="")
    {
        return false;
    }
    $socket=fsockopen("ssl://smtp.gmail.com",465,$errno,$errstr,10);
    if(!$socket)
    {
        return false;
    }
    smtp_read($socket);
    smtp_send($socket,"EHLO taqseem");
    smtp_send($socket,"AUTH LOGIN");
    smtp_send($socket,base64_encode($mail_user));
    $reply=smtp_send($socket,base64_encode(str_replace(" ","",$mail_pass)));
    if(substr($reply,0,3)!="235")
    {
        fclose($socket);
        return false;
    }
    return $socket;
}

function send_mail($to,$subject,$html)
{
    include __DIR__."/mail.php";
    $socket=smtp_login();
    if(!$socket)
    {
        return false;
    }
    smtp_send($socket,"MAIL FROM:<".$mail_user.">");
    $reply=smtp_send($socket,"RCPT TO:<".$to.">");
    if(substr($reply,0,3)!="250")
    {
        fclose($socket);
        return false;
    }
    smtp_send($socket,"DATA");
    $message="From: Taqseem <".$mail_user.">\r\n";
    $message=$message."To: <".$to.">\r\n";
    $message=$message."Subject: =?UTF-8?B?".base64_encode($subject)."?=\r\n";
    $message=$message."MIME-Version: 1.0\r\n";
    $message=$message."Content-Type: text/html; charset=UTF-8\r\n";
    $message=$message."Content-Transfer-Encoding: base64\r\n\r\n";
    $message=$message.chunk_split(base64_encode($html))."\r\n.";
    $reply=smtp_send($socket,$message);
    smtp_send($socket,"QUIT");
    fclose($socket);
    return substr($reply,0,3)=="250";
}
?>
