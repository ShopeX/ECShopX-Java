package cn.shopex.ecshopx.goods.service.presale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.domain.GoodsRelationChangeLog;
import cn.shopex.ecshopx.goods.mapper.GoodsRelationChangeLogMapper;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import cn.shopex.ecshopx.goods.repository.ItemsRepository;
import cn.shopex.ecshopx.supplier.repository.SupplierItemsRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

/** ECX-10820 预售结束自动处理服务（F-204/N1）。 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class GoodsPresaleEndProcessServiceTest {

	private static final long COMPANY_ID = 1001L;
	private static final long GOODS_ID = 2002L;
	private static final long CONFIG_ID = 88L;

	@Mock GoodsPresaleConfigRepository presaleConfigRepository;

	@Mock GoodsPresaleStockService stockService;

	@Mock ItemsRepository itemsRepository;

	@Mock SupplierItemsRepository supplierItemsRepository;

	@Mock GoodsPresaleSupplierEndTargetResolver supplierEndTargetResolver;

	@Mock GoodsRelationChangeLogMapper changeLogMapper;

	GoodsPresaleEndProcessService service;

	private static final List<Long> SUPPLIER_SKU_IDS = List.of(501L, 502L);

	@BeforeEach
	void setUp() {
		service = new GoodsPresaleEndProcessService(
				presaleConfigRepository,
				stockService,
				itemsRepository,
				supplierItemsRepository,
				supplierEndTargetResolver,
				changeLogMapper);
		when(supplierEndTargetResolver.resolveSupplierItemIds(COMPANY_ID, GOODS_ID)).thenReturn(SUPPLIER_SKU_IDS);
		when(supplierEndTargetResolver.resolveSupplierItemIds(eq(COMPANY_ID), eq(3003L))).thenReturn(List.of());
		when(stockService.clearByGoods(anyLong(), anyLong())).thenReturn(1);
	}

	private GoodsPresaleConfig config(String endAction) {
		GoodsPresaleConfig c = new GoodsPresaleConfig();
		c.setId(CONFIG_ID);
		c.setCompanyId(COMPANY_ID);
		c.setGoodsId(GOODS_ID);
		c.setEnabled(true);
		c.setEndStatus("running");
		c.setEndAction(endAction);
		c.setFailCount(0);
		return c;
	}

	/** F-204：normal_sale 结束 = 清库存 + 标记结束 + 审计，不下架。 */
	@Test
	void processDuePresalesNormalSaleClearsStockAndMarksEnded() {
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(config("normal_sale")));

		int succeeded = service.processDuePresales();

		assertThat(succeeded).isEqualTo(1);
		verify(stockService).clearByGoods(COMPANY_ID, GOODS_ID);
		verify(itemsRepository, never()).updateApproveStatusByCompanyAndGoods(anyLong(), anyLong(), any());
		verify(presaleConfigRepository).markEnded(eq(CONFIG_ID), anyInt());
		verify(changeLogMapper).insert(any(GoodsRelationChangeLog.class));
	}

	/** F-204：offline 结束 = 清库存 + 下架 + 标记结束。 */
	@Test
	void processDuePresalesOfflineTakesGoodsOffShelf() {
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(config("offline")));
		when(itemsRepository.updateApproveStatusByCompanyAndGoods(COMPANY_ID, GOODS_ID, "instock"))
				.thenReturn(2);
		when(supplierItemsRepository.offlineForPresaleEndByCompanyAndItemIds(COMPANY_ID, SUPPLIER_SKU_IDS))
				.thenReturn(1);

		int succeeded = service.processDuePresales();

		assertThat(succeeded).isEqualTo(1);
		verify(itemsRepository).updateApproveStatusByCompanyAndGoods(COMPANY_ID, GOODS_ID, "instock");
		verify(supplierItemsRepository).offlineForPresaleEndByCompanyAndItemIds(COMPANY_ID, SUPPLIER_SKU_IDS);
		verify(presaleConfigRepository).markEnded(eq(CONFIG_ID), anyInt());
	}

	/** 下架失败：单条隔离，fail_count 累加，不计成功。 */
	@Test
	void processFailureIncrementsFailCountWithoutBlockingBatch() {
		GoodsPresaleConfig failed = config("offline");
		GoodsPresaleConfig ok = config("normal_sale");
		ok.setId(99L);
		ok.setGoodsId(3003L);
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(failed, ok));
		when(itemsRepository.updateApproveStatusByCompanyAndGoods(COMPANY_ID, GOODS_ID, "instock"))
				.thenReturn(0);
		when(supplierItemsRepository.offlineForPresaleEndByCompanyAndItemIds(COMPANY_ID, SUPPLIER_SKU_IDS))
				.thenReturn(0);

		int succeeded = service.processDuePresales();

		assertThat(succeeded).isEqualTo(1);
		verify(presaleConfigRepository).markFailed(eq(CONFIG_ID), anyInt(), eq(1), any());
		verify(presaleConfigRepository, never()).markFailed(eq(99L), anyInt(), anyInt(), any());
	}

	/** 连续失败达阈值：end_status 置 failed 停止自动重试。 */
	@Test
	void repeatedFailureMarksEndedStatusAsFailed() {
		GoodsPresaleConfig failing = config("offline");
		failing.setFailCount(4);
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(failing));
		when(itemsRepository.updateApproveStatusByCompanyAndGoods(COMPANY_ID, GOODS_ID, "instock"))
				.thenReturn(0);
		when(supplierItemsRepository.offlineForPresaleEndByCompanyAndItemIds(COMPANY_ID, SUPPLIER_SKU_IDS))
				.thenReturn(0);

		service.processDuePresales();

		verify(presaleConfigRepository).markFailed(eq(CONFIG_ID), anyInt(), eq(5), any());
	}

	/** 已是 instock/不可售时更新 0 行仍应完成结束（避免误判失败）。 */
	@Test
	void processDuePresalesOfflineSucceedsWhenAlreadyInStock() {
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(config("offline")));
		when(supplierEndTargetResolver.resolveSupplierItemIds(COMPANY_ID, GOODS_ID)).thenReturn(List.of());
		when(itemsRepository.updateApproveStatusByCompanyAndGoods(COMPANY_ID, GOODS_ID, "instock"))
				.thenReturn(0);
		when(itemsRepository.listByCompanyIdAndGoodsId(COMPANY_ID, GOODS_ID, false))
				.thenReturn(List.of());

		int succeeded = service.processDuePresales();

		assertThat(succeeded).isEqualTo(1);
		verify(presaleConfigRepository).markEnded(eq(CONFIG_ID), anyInt());
		verify(presaleConfigRepository, never()).markFailed(anyLong(), anyInt(), anyInt(), any());
	}

	/** 仅供应商 SKU 存在时，平台下架 0 行但供应商下架成功仍算完成。 */
	@Test
	void processDuePresalesOfflineSucceedsWhenOnlySupplierSkusUpdated() {
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(config("offline")));
		when(itemsRepository.updateApproveStatusByCompanyAndGoods(COMPANY_ID, GOODS_ID, "instock"))
				.thenReturn(0);
		when(supplierItemsRepository.offlineForPresaleEndByCompanyAndItemIds(COMPANY_ID, SUPPLIER_SKU_IDS))
				.thenReturn(2);

		int succeeded = service.processDuePresales();

		assertThat(succeeded).isEqualTo(1);
		verify(presaleConfigRepository).markEnded(eq(CONFIG_ID), anyInt());
	}

	/** 幂等：end_status 已非 running 的行不会被重复扫描（由仓储条件保证），服务层直接跳过。 */
	@Test
	void alreadyEndedConfigIsSkipped() {
		GoodsPresaleConfig ended = config("normal_sale");
		ended.setEndStatus("ended");
		when(presaleConfigRepository.listDueForEndProcessing(anyInt(), anyInt()))
				.thenReturn(List.of(ended));

		int succeeded = service.processDuePresales();

		assertThat(succeeded).isEqualTo(1);
		verify(stockService, never()).clearByGoods(anyLong(), anyLong());
		verify(presaleConfigRepository, never()).markEnded(anyLong(), anyInt());
	}
}
