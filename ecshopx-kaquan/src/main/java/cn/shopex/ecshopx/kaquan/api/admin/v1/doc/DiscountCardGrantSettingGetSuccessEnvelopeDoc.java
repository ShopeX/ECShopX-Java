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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取优惠券发放管理配置成功信封（标准 ApiResult，DiscountCardController.getCouponCardGrantSetting）。
 * data 为 Redis Hash 全量字段（{@code CouponCardGrantSettingWriteService.loadAll}：HGETALL key=coupongrantset{company_id}，
 * 值一律 String，null → 空串）；写入方 {@code save} 仅写 coupons/limit_cycle/grant_per_user_total/grant_total 四键，
 * 故固定键即此 4 个；从未保存或 Redis 异常（loadAll 捕获 RuntimeException 返回空 Map）→ data={}。
 * 值为 save 端点原样字符串化的存储值（coupons 为 PHP falsy 时归一空串），语义由写入方决定。
 */
@Schema(name = "DiscountCardGrantSettingGetSuccessEnvelope")
public class DiscountCardGrantSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "发放管理配置（Redis Hash 全量；从未保存/Redis 异常时为空对象 {}）")
	public DiscountCardGrantSettingGetDataDoc data;

	@Schema(name = "DiscountCardGrantSettingGetData")
	public static class DiscountCardGrantSettingGetDataDoc {

		@Schema(
				description = "优惠券发放配置（save 端点写入的字符串值；请求值 PHP falsy——null/false/0/\"0\"/空串/空集合/空 Map——时存空串）",
				example = "1")
		public String coupons;

		@Schema(description = "限制周期（save 端点原样字符串化存储；缺省空串）", example = "1")
		public String limit_cycle;

		@Schema(description = "每人发放总量（save 端点原样字符串化存储；缺省空串）", example = "1")
		public String grant_per_user_total;

		@Schema(description = "发放总量（save 端点原样字符串化存储；缺省空串）", example = "100")
		public String grant_total;
	}
}