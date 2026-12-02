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
 * 仅 OpenAPI 文档；保存优惠券发放管理配置成功信封（标准 ApiResult，DiscountCardController.setCouponCardGrantSetting）。
 * data 固定 {result:"ok"|"fail"}：{@code CouponCardGrantSettingWriteService.save} Redis putAll 成功 → true → "ok"；
 * RuntimeException 被捕获（log.warn）→ false → "fail"（**仍 HTTP 200 业务码 200**）。
 * 副作用：Redis Hash putAll（key=coupongrantset{company_id}，4 字段 coupons/limit_cycle/grant_per_user_total/grant_total）；
 * 类级 @ShopLog 于非 GET 完成后写操作员日志；无写库。
 */
@Schema(name = "DiscountCardGrantSettingSetSuccessEnvelope")
public class DiscountCardGrantSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（Redis 写失败亦 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果")
	public DiscountCardGrantSettingSetDataDoc data;

	@Schema(name = "DiscountCardGrantSettingSetData")
	public static class DiscountCardGrantSettingSetDataDoc {

		@Schema(description = "保存结果：ok（Redis putAll 成功）/ fail（Redis 异常被捕获）", example = "ok")
		public String result;
	}
}