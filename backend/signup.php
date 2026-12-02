<?php
include "conn.php";

$name=mysqli_real_escape_string($conn, trim($_POST["name"]));
$email=mysqli_real_escape_string($conn, strtolower(trim($_POST["email"])));
$password=password_hash($_POST["password"], PASSWORD_DEFAULT);
$role=$_POST["role"];
if($role!="coordinator")
{
    $role="volunteer";
}

$res=array();

if($name=="" || $email=="" || $_POST["password"]=="")
{
    $res["status"]=0;
    $res["msg"]="Fill all fields";
    echo json_encode($res);
    exit();
}

$check="SELECT * FROM `users` WHERE `email` = '$email'";
$result=mysqli_query($conn, $check);
if($result && mysqli_num_rows($result)>0)
{
    $res["status"]=2;
    $res["msg"]="Email already registered";
    echo json_encode($res);
    exit();
}

$query="INSERT INTO `users`(`name`, `email`, `password`, `role`) VALUES ('$name','$email','$password','$role')";
if(mysqli_query($conn, $query))
    {
        $res["status"]=1;
        $res["id"]=mysqli_insert_id($conn);
        $res["name"]=trim($_POST["name"]);
        $res["email"]=strtolower(trim($_POST["email"]));
        $res["role"]=$role;
        $res["msg"]="Successfully signed up";
    }
    else{
        $res["status"]=0;
        $res["msg"]="Failed to sign up";
    }

    echo json_encode($res);

?>
