<?php
include "conn.php";
include "fcm.php";

$uid=mysqli_real_escape_string($conn, $_POST["uid"]);
$drive_id=intval($_POST["drive_id"]);
$token=intval($_POST["token"]);
$name=mysqli_real_escape_string($conn, trim($_POST["name"]));
$cnic=mysqli_real_escape_string($conn, $_POST["cnic"]);
$phone=mysqli_real_escape_string($conn, $_POST["phone"]);
$area=mysqli_real_escape_string($conn, trim($_POST["area"]));
$members=intval($_POST["members"]);
$needs=mysqli_real_escape_string($conn, $_POST["needs"]);
$urgency=mysqli_real_escape_string($conn, $_POST["urgency"]);
$photo=$_POST["photo"];
$added_by=intval($_POST["added_by"]);
$created_at=intval($_POST["created_at"]);

$res=array();

if($uid=="" || $name=="" || $cnic=="")
{
    $res["status"]=0;
    $res["msg"]="Failed to upload";
    echo json_encode($res);
    exit();
}

$path="";
if($photo!="")
{
    $path="images/".uniqid().".jpg";
    file_put_contents($path, base64_decode($photo));
}

$is_new=true;
$check=mysqli_query($conn, "SELECT * FROM `families` WHERE `uid` = '$uid'");
if($check && mysqli_num_rows($check)>0)
{
    $is_new=false;
    $old=mysqli_fetch_array($check);
    if($path=="")
    {
        $path=$old['photo'];
    }
    else if($old['photo']!="" && file_exists($old['photo']))
    {
        unlink($old['photo']);
    }
    $query="UPDATE `families` SET `token` = '$token', `name` = '$name', `cnic` = '$cnic', `phone` = '$phone', `area` = '$area', `members` = '$members', `needs` = '$needs', `urgency` = '$urgency', `photo` = '$path' WHERE `families`.`uid` = '$uid'";
}
else
{
    $query="INSERT INTO `families`(`uid`, `drive_id`, `token`, `name`, `cnic`, `phone`, `area`, `members`, `needs`, `urgency`, `photo`, `added_by`, `created_at`) VALUES ('$uid','$drive_id','$token','$name','$cnic','$phone','$area','$members','$needs','$urgency','$path','$added_by','$created_at')";
}

$coordinator=0;
$drive=mysqli_query($conn, "SELECT * FROM `drives` WHERE `id` = $drive_id");
if($drive && mysqli_num_rows($drive)>0)
{
    $row=mysqli_fetch_array($drive);
    $coordinator=$row['coordinator_id'];
}

if(mysqli_query($conn, $query))
    {
        $same=mysqli_query($conn, "SELECT * FROM `families` WHERE `drive_id` = $drive_id AND `cnic` = '$cnic' AND `uid` <> '$uid' AND `merged_into` = '' ORDER BY `id` ASC");
        while($other=mysqli_fetch_array($same))
        {
            $first=$other['uid'];
            $flagged=mysqli_query($conn, "SELECT * FROM `duplicates` WHERE (`family_a` = '$first' AND `family_b` = '$uid') OR (`family_a` = '$uid' AND `family_b` = '$first')");
            if(mysqli_num_rows($flagged)==0)
            {
                $now=round(microtime(true)*1000);
                mysqli_query($conn, "INSERT INTO `duplicates`(`drive_id`, `family_a`, `family_b`, `status`, `created_at`) VALUES ('$drive_id','$first','$uid','pending','$now')");
                $dup_id=mysqli_insert_id($conn);
                $tokens=$cnic."|".$other['token']."|".$token;
                mysqli_query($conn, "INSERT INTO `notifications`(`drive_id`, `user_id`, `from_id`, `type`, `ref`, `text`, `created_at`) VALUES ('$drive_id','$coordinator','$added_by','duplicate','$dup_id','$tokens','$now')");
                $data=array();
                $data['type']="duplicate";
                $data['ref']=strval($dup_id);
                $data['text']=$tokens;
                send_push($conn,$coordinator,$data);
            }
        }

        if($is_new && $urgency!="normal" && $coordinator!=$added_by)
        {
            $now=round(microtime(true)*1000);
            mysqli_query($conn, "INSERT INTO `notifications`(`drive_id`, `user_id`, `from_id`, `type`, `ref`, `created_at`) VALUES ('$drive_id','$coordinator','$added_by','urgent','$uid','$now')");
            $data=array();
            $data['type']="urgent";
            $data['ref']=$_POST["uid"];
            $data['name']=trim($_POST["name"]);
            $data['members']=strval($members);
            $data['area']=trim($_POST["area"]);
            $data['by']=user_name($conn,$added_by);
            send_push($conn,$coordinator,$data);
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
