package cn.shopex.ecshopx.orders.service.normal.create;

import cn.shopex.ecshopx.common.order.normal.PresalePurchasedQtyPort;
import cn.shopex.ecshopx.orders.mapper.OrdersPresalePurchasedQtyMapper;
import org.springframework.stereotype.Service;

/** 预售限购已购数量统计实现（ECX-10797，接口在 common，实现在 orders）。 */
@Service
public class OrdersPresalePurchasedQtyPortImpl implements PresalePurchasedQtyPort {

	private final OrdersPresalePurchasedQtyMapper mapper;

	public OrdersPresalePurchasedQtyPortImpl(OrdersPresalePurchasedQtyMapper mapper) {
		this.mapper = mapper;
	}

	@Override
	public long purchasedQtyAfterDepositPaid(long companyId, long userId, long goodsId) {
		return mapper.sumPurchasedQty(companyId, userId, goodsId);
	}
}
