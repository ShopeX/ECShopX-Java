package cn.shopex.ecshopx.orders.service.payment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.dispatch.JushuitanTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.OrdersTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.common.dispatch.WdtErpTradeFinishDispatchPublisher;
import cn.shopex.ecshopx.orders.domain.NormalOrders;
import cn.shopex.ecshopx.orders.domain.OrderPresalePaymentNode;
import cn.shopex.ecshopx.orders.domain.Trade;
import cn.shopex.ecshopx.orders.domain.OrderAssociations;
import cn.shopex.ecshopx.supplier.domain.SupplierOrder;
import cn.shopex.ecshopx.supplier.mapper.SupplierOrderMapper;
import cn.shopex.ecshopx.orders.mapper.NormalOrdersMapper;
import cn.shopex.ecshopx.orders.mapper.OrderPresalePaymentNodeMapper;
import cn.shopex.ecshopx.orders.mapper.TradeMapper;
import cn.shopex.ecshopx.orders.service.normal.create.OrderPresalePaymentStateService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishNormalOrderPaySuccessApplyService;
import cn.shopex.ecshopx.orders.service.tradefinish.OrdersTradeFinishReconcileService;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import cn.shopex.ecshopx.orders.service.resource.OrderFulfillResourceServiceTestSupport;

/** Exercises the callback and TradeFinish with the real presale state machine and in-memory mapper state. */
class OrdersTradePaymentCallbackServicePresaleOwnershipTest {

    @BeforeAll
    static void initializeMetadata() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, NormalOrders.class);
        TableInfoHelper.initTableInfo(assistant, OrderPresalePaymentNode.class);
        TableInfoHelper.initTableInfo(assistant, Trade.class);
        TableInfoHelper.initTableInfo(assistant, SupplierOrder.class);
        TableInfoHelper.initTableInfo(assistant, OrderAssociations.class);
    }

    @ParameterizedTest
    @CsvSource({"self,false", "supplier,false", "self,true", "supplier,true"})
    @SuppressWarnings({"unchecked", "rawtypes"})
    void depositPaymentMustLeaveCashTailUnpaid(String holder, boolean deferred) {
        NormalOrders order = new NormalOrders();
        order.setCompanyId(38L);
        order.setOrderId(5462404000320261L);
        order.setOrderHolder(holder);
        order.setSupplierId(0);
        order.setIsPresale(true);
        order.setPresaleSnapshot("{\"presale_type\":\"deposit\",\"tail_start\":2000000000}");
        order.setOrderStatus("NOTPAY");
        order.setPayStatus("NOTPAY");

        OrderPresalePaymentNode deposit = node(305L, "deposit", 13, 9);
        OrderPresalePaymentNode tail = node(306L, "tail", 222, 91);
        NormalOrdersMapper orders = mock(NormalOrdersMapper.class);
        OrderPresalePaymentNodeMapper nodes = mock(OrderPresalePaymentNodeMapper.class);
        when(orders.selectOne(any())).thenAnswer(invocation -> order);
        when(orders.update(any(), any(LambdaUpdateWrapper.class))).thenAnswer(invocation -> {
            applyUpdate(order, invocation.getArgument(1));
            return 1;
        });
        when(nodes.selectOne(any())).thenAnswer(invocation -> {
            var query = (com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<?>) invocation.getArgument(0);
            query.getSqlSegment();
            return query.getParamNameValuePairs().containsValue("deposit") ? deposit : tail;
        });
        when(nodes.update(any(), any(LambdaUpdateWrapper.class))).thenAnswer(invocation -> {
            LambdaUpdateWrapper<?> update = invocation.getArgument(1);
            update.getSqlSegment();
            Object target = update.getParamNameValuePairs().containsValue(305L) ? deposit : tail;
            applyUpdate(target, update);
            return 1;
        });

        OrderPresalePaymentStateService state = new OrderPresalePaymentStateService(
                nodes, orders, mock(ObjectProvider.class), mock(ObjectProvider.class),
                mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
                mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
                mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
        SupplierOrder supplier = new SupplierOrder();
        supplier.setOrderStatus("NOTPAY");
        supplier.setPayStatus("NOTPAY");
        SupplierOrderMapper suppliers = mock(SupplierOrderMapper.class);
        when(suppliers.update(any(), any(LambdaUpdateWrapper.class))).thenAnswer(invocation -> {
            if ("supplier".equals(holder)) {
                applyUpdate(supplier, invocation.getArgument(1));
                return 1;
            }
            return 0;
        });
        OrdersTradeFinishNormalOrderPaySuccessApplyService finish =
                new OrdersTradeFinishNormalOrderPaySuccessApplyService(
                        orders, mock(cn.shopex.ecshopx.orders.mapper.NormalOrdersItemsMapper.class),
                        mock(cn.shopex.ecshopx.orders.mapper.OrderAssociationsMapper.class),
                        suppliers,
                        mock(cn.shopex.ecshopx.orders.service.setting.OrderValiditySettingRedisReadService.class),
                        state, mock(cn.shopex.ecshopx.common.dispatch.ThirdPartyTradeUpdateDispatchPublisher.class),
                        mock(cn.shopex.ecshopx.common.resource.OrderCouponResourcePort.class),
                        mock(cn.shopex.ecshopx.common.resource.OrderPointResourcePort.class),
                        mock(cn.shopex.ecshopx.common.resource.OrderQuotaResourcePort.class));
        finish.setOrderFulfillResourceService(OrderFulfillResourceServiceTestSupport.mockNoop());
        TradeMapper trades = mock(TradeMapper.class);
        OrdersTradeFinishReconcileService reconcile = new OrdersTradeFinishReconcileService(
                orders, trades, finish, mock(cn.shopex.ecshopx.aftersales.service.AftersalesRefundService.class));
        OrdersTradeFinishDispatchPublisher publisher = mock(OrdersTradeFinishDispatchPublisher.class);
        java.util.concurrent.atomic.AtomicReference<Map<String, Object>> pending =
                new java.util.concurrent.atomic.AtomicReference<>();
        doAnswer(invocation -> {
            Map<String, Object> payload = invocation.getArgument(0);
            if (deferred) {
                pending.set(payload);
            } else {
                reconcile.reconcile(payload);
            }
            return null;
        }).when(publisher).publish(any());

        Trade trade = new Trade();
        trade.setTradeId("97855462404000370261");
        trade.setOrderId("5462404000320261");
        trade.setCompanyId("38");
        trade.setSupplierId(0);
        trade.setTradeSourceType("normal_normal");
        trade.setTradeState("NOTPAY");
        trade.setPayFee(4);
        trade.setTotalFee(135);
        when(trades.selectById(any())).thenAnswer(invocation -> trade);
        when(trades.selectOne(any())).thenAnswer(invocation -> trade);
        when(trades.update(any(), any(LambdaUpdateWrapper.class))).thenAnswer(invocation -> {
            applyUpdate(trade, invocation.getArgument(1));
            return 1;
        });
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        when(redis.opsForHash()).thenReturn(mock(HashOperations.class));
        when(redis.opsForValue()).thenReturn(mock(ValueOperations.class));

        OrdersTradePaymentCallbackService callback = new OrdersTradePaymentCallbackService(
                trades, new ObjectMapper(), redis,
                mock(JushuitanTradeFinishDispatchPublisher.class), publisher,
                mock(WdtErpTradeFinishDispatchPublisher.class), mock(ObjectProvider.class));
        callback.applyTradePaymentNotify(trade.getTradeId(), "SUCCESS",
                Map.of("pay_type", "wxpay", "transaction_id", "4500000623202612157504934584"));

        if (deferred) {
            reconcile.reconcile(pending.get());
        }
        System.out.printf("holder=%s deferred=%s deposit=%s tail=%s order=%s/%s depositTrade=%s tailTrade=%s payFee=%s%n",
                holder, deferred, deposit.getPayStatus(), tail.getPayStatus(), order.getOrderStatus(), order.getPayStatus(),
                deposit.getTradeId(), tail.getTradeId(), trade.getPayFee());
        assertThat(deposit.getPayStatus()).isEqualTo("PAYED");
        assertThat(tail.getPayStatus()).as("cash tail must remain unpaid for holder=%s", holder).isEqualTo("NOTPAY");
        assertThat(order.getPayStatus()).isEqualTo("ADVANCE_PAY");
        assertThat(order.getOrderStatus()).isEqualTo("NOTPAY");
        if ("supplier".equals(holder)) {
            assertThat(supplier.getPayStatus()).isEqualTo("ADVANCE_PAY");
            assertThat(supplier.getOrderStatus()).isEqualTo("NOTPAY");
        }

        // Replaying the successful deposit event must leave the cash tail unpaid.
        reconcile.reconcile(new ObjectMapper()
                .setPropertyNamingStrategy(com.fasterxml.jackson.databind.PropertyNamingStrategies.SNAKE_CASE)
                .convertValue(trade, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {}));
        assertThat(tail.getPayStatus()).isEqualTo("NOTPAY");

        trade.setTradeId("independent-tail-trade");
        trade.setTradeState("NOTPAY");
        trade.setPayFee(131);
        callback.applyTradePaymentNotify(trade.getTradeId(), "SUCCESS",
                Map.of("pay_type", "wxpay", "transaction_id", "independent-tail-transaction"));
        if (deferred) {
            reconcile.reconcile(pending.get());
        }
        assertThat(tail.getPayStatus()).isEqualTo("PAYED");
        assertThat(tail.getTradeId()).isEqualTo("independent-tail-trade");
        assertThat(deposit.getTradeId()).isEqualTo("97855462404000370261");
        assertThat(order.getOrderStatus()).isEqualTo("PAYED");
        assertThat(order.getPayStatus()).isEqualTo("PAYED");
        if ("supplier".equals(holder)) {
            assertThat(supplier.getOrderStatus()).isEqualTo("PAYED");
            assertThat(supplier.getPayStatus()).isEqualTo("PAYED");
        }
    }

    private static OrderPresalePaymentNode node(long id, String type, int amount, int points) {
        OrderPresalePaymentNode node = new OrderPresalePaymentNode();
        node.setId(id);
        node.setCompanyId(38L);
        node.setOrderId(5462404000320261L);
        node.setNodeType(type);
        node.setAmount(amount);
        node.setPointFee(points);
        node.setDepositFee(0);
        node.setPayStatus("NOTPAY");
        return node;
    }

    private static void applyUpdate(Object target, LambdaUpdateWrapper<?> update) {
        String assignments = update.getSqlSet();
        BeanWrapper bean = new BeanWrapperImpl(target);
        Matcher matcher = Pattern.compile("([a-z_]+)\\s*=\\s*#\\{ew.paramNameValuePairs\\.(MPGENVAL\\d+)}").matcher(assignments);
        while (matcher.find()) {
            String[] parts = matcher.group(1).split("_");
            StringBuilder property = new StringBuilder(parts[0]);
            for (int index = 1; index < parts.length; index++) {
                property.append(Character.toUpperCase(parts[index].charAt(0))).append(parts[index].substring(1));
            }
            bean.setPropertyValue(property.toString(), update.getParamNameValuePairs().get(matcher.group(2)));
        }
    }
}
