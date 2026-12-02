<?php
function drive_info($conn, $drive_id, $user_id)
{
    $data=array();
    $result=mysqli_query($conn,"SELECT `drives`.*, `users`.`name` AS `coordinator_name` FROM `drives`, `users` WHERE `drives`.`coordinator_id` = `users`.`id` AND `drives`.`id` = $drive_id");
    $row=mysqli_fetch_array($result);
    $data['id']=$row['id'];
    $data['code']=$row['code'];
    $data['name']=$row['name'];
    $data['area']=$row['area'];
    $data['starts']=$row['starts'];
    $data['ends']=$row['ends'];
    $data['organisation']=$row['organisation'];
    $data['notes']=$row['notes'];
    $data['coordinator_id']=$row['coordinator_id'];
    $data['coordinator_name']=$row['coordinator_name'];

    $data['items']=array();
    $items=mysqli_query($conn,"SELECT * FROM `items` WHERE `drive_id` = $drive_id ORDER BY `items`.`id` ASC");
    while($item=mysqli_fetch_array($items))
    {
        $one=array();
        $one['id']=$item['id'];
        $one['name']=$item['name'];
        $one['per_family']=$item['per_family'];
        $one['stock']=$item['stock'];
        array_push($data['items'],$one);
    }

    $data['token_start']=0;
    $data['token_end']=0;
    $data['volunteers']=0;
    $data['names']=array();
    $members=mysqli_query($conn,"SELECT `members`.*, `users`.`name` FROM `members`, `users` WHERE `members`.`user_id` = `users`.`id` AND `members`.`drive_id` = $drive_id ORDER BY `members`.`id` ASC");
    while($member=mysqli_fetch_array($members))
    {
        if($member['user_id']==$user_id)
        {
            $data['token_start']=$member['token_start'];
            $data['token_end']=$member['token_end'];
        }
        if($member['user_id']!=$row['coordinator_id'])
        {
            $data['volunteers']=$data['volunteers']+1;
            if(count($data['names'])<4)
            {
                array_push($data['names'],$member['name']);
            }
        }
    }

    $data['families']=0;
    $data['served']=0;
    $item_count=count($data['items']);
    $families=mysqli_query($conn,"SELECT `uid` FROM `families` WHERE `drive_id` = $drive_id AND `merged_into` = ''");
    while($family=mysqli_fetch_array($families))
    {
        $data['families']=$data['families']+1;
        $uid=$family['uid'];
        $got=mysqli_query($conn,"SELECT COUNT(DISTINCT `handover_items`.`item_id`) AS `got` FROM `handovers`, `handover_items` WHERE `handover_items`.`handover_uid` = `handovers`.`uid` AND `handovers`.`family_uid` = '$uid'");
        $count=mysqli_fetch_array($got);
        if($item_count>0 && $count['got']>=$item_count)
        {
            $data['served']=$data['served']+1;
        }
    }

    return $data;
}
?>
