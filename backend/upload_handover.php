<?php
include "conn.php";

$uid=mysqli_real_escape_string($conn, $_POST["uid"]);
$drive_id=intval($_POST["drive_id"]);
$family_uid=mysqli_real_escape_string($conn, $_POST["family_uid"]);
$photo=$_POST["photo"];
$given_by=intval($_POST["given_by"]);
$created_at=intval($_POST["created_at"]);
$items=json_decode($_POST["items"], true);

$res=array();

if($uid=="" || $family_uid=="" || !is_array($items) || count($items)==0)
{
    $res["status"]=0;
    $res["msg"]="Failed to upload";
    echo json_encode($res);
    exit();
}

$check=mysqli_query($conn, "SELECT * FROM `handovers` WHERE `uid` = '$uid'");
if($check && mysqli_num_rows($check)>0)
{
    $old=mysqli_fetch_array($check);
    $path=$old['photo'];
    if($path=="" && $photo!="")
    {
        $path="images/".uniqid().".jpg";
        file_put_contents($path, base64_decode($photo));
        mysqli_query($conn, "UPDATE `handovers` SET `photo` = '$path' WHERE `handovers`.`uid` = '$uid'");
    }
    $res["status"]=1;
    $res["photo_url"]="";
    if($path!="")
    {
        $res["photo_url"]="http://".$_SERVER['HTTP_HOST']."/taqseem/".$path;
    }
    $res["msg"]="Already uploaded";
    echo json_encode($res);
    exit();
}

$path="";
if($photo!="")
{
    $path="images/".uniqid().".jpg";
    file_put_contents($path, base64_decode($photo));
}

$query="INSERT INTO `handovers`(`uid`, `drive_id`, `family_uid`, `photo`, `given_by`, `created_at`) VALUES ('$uid','$drive_id','$family_uid','$path','$given_by','$created_at')";
if(mysqli_query($conn, $query))
    {
        foreach($items as $item)
        {
            $item_id=intval($item["item_id"]);
            $qty=intval($item["qty"]);
            $reason=mysqli_real_escape_string($conn, $item["reason"]);
            mysqli_query($conn, "INSERT INTO `handover_items`(`handover_uid`, `item_id`, `qty`, `reason`) VALUES ('$uid','$item_id','$qty','$reason')");
        }
        $res["status"]=1;
        $res["photo_url"]="";
        if($path!="")
        {
            $res["photo_url"]="http://".$_SERVER['HTTP_HOST']."/taqseem/".$path;
        }
        $res["msg"]="Successfully uploaded";
    }
    else{
        if($photo!="" && file_exists($path))
        {
            unlink($path);
        }
        $res["status"]=0;
        $res["msg"]="Failed to upload";
    }

    echo json_encode($res);

?>
