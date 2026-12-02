<?php
function base64url($text)
{
    return rtrim(strtr(base64_encode($text),"+/","-_"),"=");
}

function fcm_access_token($key)
{
    $cache=sys_get_temp_dir()."/taqseem_fcm_token.json";
    if(file_exists($cache))
    {
        $saved=json_decode(file_get_contents($cache),true);
        if($saved && $saved['expires']>time()+60)
        {
            return $saved['token'];
        }
    }
    $now=time();
    $header=base64url(json_encode(array("alg"=>"RS256","typ"=>"JWT")));
    $claims=array();
    $claims['iss']=$key['client_email'];
    $claims['scope']="https://www.googleapis.com/auth/firebase.messaging";
    $claims['aud']=$key['token_uri'];
    $claims['iat']=$now;
    $claims['exp']=$now+3600;
    $payload=base64url(json_encode($claims));
    $signature="";
    openssl_sign($header.".".$payload,$signature,$key['private_key'],"SHA256");
    $jwt=$header.".".$payload.".".base64url($signature);

    $ch=curl_init($key['token_uri']);
    curl_setopt($ch,CURLOPT_POST,true);
    curl_setopt($ch,CURLOPT_POSTFIELDS,http_build_query(array("grant_type"=>"urn:ietf:params:oauth:grant-type:jwt-bearer","assertion"=>$jwt)));
    curl_setopt($ch,CURLOPT_RETURNTRANSFER,true);
    curl_setopt($ch,CURLOPT_CONNECTTIMEOUT,3);
    curl_setopt($ch,CURLOPT_TIMEOUT,6);
    $result=json_decode(curl_exec($ch),true);
    curl_close($ch);
    if(!$result || !isset($result['access_token']))
    {
        return "";
    }
    file_put_contents($cache,json_encode(array("token"=>$result['access_token'],"expires"=>$now+$result['expires_in'])));
    return $result['access_token'];
}

function send_push($conn,$to,$data)
{
    $result=mysqli_query($conn,"SELECT `fcm_token` FROM `users` WHERE `id`='$to'");
    $row=mysqli_fetch_array($result);
    if(!$row || $row['fcm_token']=="")
    {
        return false;
    }
    $path=__DIR__."/service_account.json";
    if(!file_exists($path))
    {
        return false;
    }
    $key=json_decode(file_get_contents($path),true);
    $access=fcm_access_token($key);
    if($access=="")
    {
        return false;
    }

    $message=array();
    $message['token']=$row['fcm_token'];
    $message['data']=$data;
    $message['android']=array("priority"=>"high");

    $ch=curl_init("https://fcm.googleapis.com/v1/projects/".$key['project_id']."/messages:send");
    curl_setopt($ch,CURLOPT_POST,true);
    curl_setopt($ch,CURLOPT_HTTPHEADER,array("Authorization: Bearer ".$access,"Content-Type: application/json; charset=UTF-8"));
    curl_setopt($ch,CURLOPT_POSTFIELDS,json_encode(array("message"=>$message)));
    curl_setopt($ch,CURLOPT_RETURNTRANSFER,true);
    curl_setopt($ch,CURLOPT_CONNECTTIMEOUT,3);
    curl_setopt($ch,CURLOPT_TIMEOUT,6);
    curl_exec($ch);
    $code=curl_getinfo($ch,CURLINFO_HTTP_CODE);
    curl_close($ch);
    if($code==404)
    {
        mysqli_query($conn,"UPDATE `users` SET `fcm_token` = '' WHERE `users`.`id` = '$to'");
    }
    return $code==200;
}

function user_name($conn,$id)
{
    $result=mysqli_query($conn,"SELECT `name` FROM `users` WHERE `id`='$id'");
    if($row=mysqli_fetch_array($result))
    {
        return $row['name'];
    }
    return "";
}
?>
