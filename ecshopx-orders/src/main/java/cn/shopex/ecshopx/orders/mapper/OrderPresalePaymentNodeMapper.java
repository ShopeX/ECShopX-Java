package cn.shopex.ecshopx.orders.mapper;

import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/** 预售订单支付节点 Mapper（ECX-10797）。 */
@Mapper
public interface OrderPresalePaymentNodeMapper extends BaseMapper<OrderPresalePaymentNode> {
}
