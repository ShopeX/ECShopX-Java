/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.goods.service.presale;

import cn.shopex.ecshopx.goods.domain.GoodsPresaleConfig;
import cn.shopex.ecshopx.goods.repository.GoodsPresaleConfigRepository;
import org.springframework.stereotype.Service;

/**
 * 供应商 SPU 预售配置同步到平台/店铺 {@code items.goods_id}（BBC batch_sync_to_pool、B2C 同步店铺一致）。
 */
@Service
public class GoodsPresaleSupplierPlatformSyncService {

	private final GoodsPresaleConfigRepository goodsPresaleConfigRepository;

	public GoodsPresaleSupplierPlatformSyncService(GoodsPresaleConfigRepository goodsPresaleConfigRepository) {
		this.goodsPresaleConfigRepository = goodsPresaleConfigRepository;
	}

	/**
	 * 将供应商侧 {@code goods_presale_config}（按 supplier {@code goods_id}）复制到平台副本 SPU。
	 * 无供应商配置时不写平台行。
	 */
	public void copySupplierConfigToPlatformGoods(long companyId, long supplierSpuGoodsId, long platformSpuGoodsId) {
		if (companyId <= 0 || supplierSpuGoodsId <= 0 || platformSpuGoodsId <= 0) {
			return;
		}
		if (supplierSpuGoodsId == platformSpuGoodsId) {
			return;
		}
		GoodsPresaleConfig source = goodsPresaleConfigRepository.findByCompanyAndGoods(companyId, supplierSpuGoodsId);
		if (source == null) {
			return;
		}
		GoodsPresaleConfig target = goodsPresaleConfigRepository.findByCompanyAndGoods(companyId, platformSpuGoodsId);
		if (target == null) {
			target = new GoodsPresaleConfig();
			target.setCompanyId(companyId);
			target.setGoodsId(platformSpuGoodsId);
		}
		copyPresaleFields(source, target);
		target.setCompanyId(companyId);
		target.setGoodsId(platformSpuGoodsId);
		int now = (int) (System.currentTimeMillis() / 1000L);
		if (target.getCreated() == null) {
			target.setCreated(now);
		}
		target.setUpdated(now);
		goodsPresaleConfigRepository.save(target);
	}

	private static void copyPresaleFields(GoodsPresaleConfig from, GoodsPresaleConfig to) {
		to.setEnabled(from.getEnabled());
		to.setPresaleType(from.getPresaleType());
		to.setDepositMode(from.getDepositMode());
		to.setDepositRatio(from.getDepositRatio());
		to.setDepositAmount(from.getDepositAmount());
		to.setDepositRefundable(from.getDepositRefundable());
		to.setDepositStart(from.getDepositStart());
		to.setDepositEnd(from.getDepositEnd());
		to.setTailStart(from.getTailStart());
		to.setTailEnd(from.getTailEnd());
		to.setFullStart(from.getFullStart());
		to.setFullEnd(from.getFullEnd());
		to.setShipRule(from.getShipRule());
		to.setShipDate(from.getShipDate());
		to.setShipDays(from.getShipDays());
		to.setLimitEnabled(from.getLimitEnabled());
		to.setLimitNum(from.getLimitNum());
		to.setSpecialUserOnly(from.getSpecialUserOnly());
		to.setGradeIds(from.getGradeIds());
		to.setEndAction(from.getEndAction());
		to.setEndStatus(from.getEndStatus());
		to.setEndedAt(from.getEndedAt());
		to.setFailCount(from.getFailCount());
		to.setLastError(from.getLastError());
	}
}