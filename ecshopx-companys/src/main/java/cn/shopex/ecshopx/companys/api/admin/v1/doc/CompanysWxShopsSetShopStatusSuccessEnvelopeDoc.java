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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置门店状态成功信封，对应
 * {@code ApiResult.ok({status:true})}（控制器 :1099-1101）。
 * 副作用（{@code WxShopsSetShopStatusService.setShopStatus}:68-82，@Transactional）：
 * 按 wx_shop_id + company_id 双条件更新 is_open（归一/CAST 后值）与 updated（当前秒）。
 */
@Schema(name = "CompanysWxShopsSetShopStatusSuccessEnvelope")
public class CompanysWxShopsSetShopStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "设置结果（恒 1 键）")
	public CompanysWxShopsSetShopStatusDataDoc data;

	@Schema(name = "CompanysWxShopsSetShopStatusData")
	public static class CompanysWxShopsSetShopStatusDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}