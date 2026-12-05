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

package cn.shopex.ecshopx.goods.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；检查是否可分享成功信封（标准 ApiResult）。ItemsUserItemShareCheckService.checkUserItemShare：
 * 设置未开启 → status=true；开启 → 会员 grade_id ∈ valid_grade 或 VIP 等级键命中 → true；否则 false + msg/page（Redis ItemShareSetting）。
 * 方法级 @FrontAuth；claims.user_id 缺失/≤0 → 真实 401（unauthorized=true → Dingo 401001）。只读。
 */
@Schema(name = "GoodsFrontCheckShareSuccessEnvelope")
public class GoodsFrontCheckShareSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分享资格 data（status 恒在；拒绝时附 msg/page）")
	public GoodsFrontCheckShareData data;

	@Schema(name = "GoodsFrontCheckShareData", description = "分享资格（true 可分享；false 附提示与跳转页）")
	public static class GoodsFrontCheckShareData {

		@Schema(description = "是否可分享（设置未开启恒 true；开启则会员 grade_id 或 VIP 等级命中 valid_grade 才 true）", example = "true")
		public Boolean status;

		@Schema(description = "拒绝提示文案（**仅 status=false**：ItemShareSetting.msg）", example = "暂无分享权限")
		public String msg;

		@Schema(description = "拒绝跳转页（**仅 status=false**：ItemShareSetting.page，Object 原样）", example = "")
		public Object page;
	}
}
