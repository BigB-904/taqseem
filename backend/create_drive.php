<?php
include "conn.php";
include "drive_info.php";

$coordinator=intval($_POST["coordinator_id"]);
$name=mysqli_real_escape_string($conn, trim($_POST["name"]));
$area=mysqli_real_escape_string($conn, trim($_POST["area"]));
$starts=mysqli_real_escape_string($conn, $_POST["starts"]);
$ends=mysqli_real_escape_string($conn, $_POST["ends"]);
$organisation=mysqli_real_escape_string($conn, trim($_POST["organisation"]));
$notes=mysqli_real_escape_string($conn, trim($_POST["notes"]));
$items=json_decode($_POST["items"], true);

$res=array();

$check="SELECT * FROM `users` WHERE `id` = $coordinator AND `role` = 'coordinator'";
$result=mysqli_query($conn, $check);
if(!$result || mysqli_num_rows($result)==0 || $name=="" || $area=="" || !is_array($items) || count($items)==0)
{
    $res["status"]=0;
    $res["msg"]="Failed to create drive";
    echo json_encode($res);
    exit();
}

$letters="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
$code="";
$taken=true;
while($taken)
{
    $code="";
    for($i=0;$i<6;$i++)
    {
        $code=$code.$letters[rand(0,strlen($letters)-1)];
    }
    $result=mysqli_query($conn, "SELECT * FROM `drives` WHERE `code` = '$code'");
    if($result && mysqli_num_rows($result)==0)
    {
        $taken=false;
    }
}

$now=round(microtime(true)*1000);

$query="INSERT INTO `drives`(`code`, `name`, `area`, `starts`, `ends`, `organisation`, `notes`, `coordinator_id`, `created_at`) VALUES ('$code','$name','$area','$starts','$ends','$organisation','$notes','$coordinator','$now')";
if(mysqli_query($conn, $query))
    {
        $drive_id=mysqli_insert_id($conn);

        foreach($items as $item)
        {
            $item_name=mysqli_real_escape_string($conn, $item["name"]);
            $per_family=intval($item["per_family"]);
            $stock=intval($item["stock"]);
            mysqli_query($conn, "INSERT INTO `items`(`drive_id`, `name`, `per_family`, `stock`) VALUES ('$drive_id','$item_name','$per_family','$stock')");
        }

        mysqli_query($conn, "INSERT INTO `members`(`drive_id`, `user_id`, `token_start`, `token_end`, `joined_at`) VALUES ('$drive_id','$coordinator','1','100','$now')");

        $res=drive_info($conn,$drive_id,$coordinator);
        $res["status"]=1;
        $res["drive_id"]=$drive_id;
        $res["msg"]="Successfully created";
    }
    else{
        $res["status"]=0;
        $res["msg"]="Failed to create drive";
    }

    echo json_encode($res);

?>
