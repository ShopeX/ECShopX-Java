package cn.shopex.ecshopx.orders.service.audit;

import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderAutoAuditService {

	private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

	private final OrderValiditySettingRedisReadService settingReadService;
	private final NormalOrdersMapper normalOrdersMapper;
	private final OrderAuditApproveService approveService;

	public int runOnce(LocalDateTime now) {
		int approved = 0;
		String hm = now.format(HM);
		for (Long companyId : settingReadService.listCompanyIdsWithSetting()) {
			Map<String, Object> setting = settingReadService.getOrderSetting(companyId);
			if (!OrderAuditSettingSupport.isAuditEnabled(setting)
					|| !OrderAuditSettingSupport.isAutoAuditEnabled(setting)) {
				continue;
			}
			boolean due = false;
			for (String time : OrderAuditSettingSupport.autoAuditTimes(setting)) {
				if (time.startsWith(hm)) {
					due = true;
					break;
				}
			}
			if (!due) {
				continue;
			}
			List<NormalOrders> orders =
					normalOrdersMapper.selectList(
							new LambdaQueryWrapper<NormalOrders>()
									.eq(NormalOrders::getCompanyId, companyId)
									.eq(NormalOrders::getOrderStatus, "PAYED")
									.eq(NormalOrders::getDeliveryStatus, "PENDING")
									.eq(NormalOrders::getAuditStatus, "processing"));
			if (orders == null) {
				continue;
			}
			for (NormalOrders order : orders) {
				if (order.getType() != null && order.getType() == 1) {
					continue;
				}
				if ("offline_pay".equals(order.getPayType() == null ? "" : order.getPayType().trim())) {
					continue;
				}
				try {
					approveService.approve(companyId, order.getOrderId(), "system", 0L, "system");
					approved++;
				} catch (Exception e) {
					log.error(
							"auto audit failed companyId={} orderId={}",
							companyId,
							order.getOrderId(),
							e);
				}
			}
		}
		return approved;
	}
}