UPDATE `orders_normal_orders`
SET `audit_status` = 'approved'
WHERE `pay_status` = 'PAYED'
  AND (`type` IS NULL OR `type` <> 1);