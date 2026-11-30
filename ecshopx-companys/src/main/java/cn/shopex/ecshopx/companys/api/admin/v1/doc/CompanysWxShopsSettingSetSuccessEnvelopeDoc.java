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
 * 仅 OpenAPI 文档；配置门店通用配置成功信封，对应
 * {@code ApiResult.ok({status:true})}（控制器 :216-218）。
 * 副作用：整键覆盖写 Redis wxShopsSetting:sha1(companyId)（仅当前语言切片）；
 * 自营分销店存在（distributor_id>0）时同步其 name/logo（brand_name/logo String.valueOf，null 归空串）
 * 并触发 distribution edit / distributor update 事件（事务提交后发布）；
 * Redis 写异常未捕获 → 500。
 */
@Schema(name = "CompanysWxShopsSettingSetSuccessEnvelope")
public class CompanysWxShopsSettingSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public CompanysWxShopsSettingSetDataDoc data;

	@Schema(name = "CompanysWxShopsSettingSetData")
	public static class CompanysWxShopsSettingSetDataDoc {

		@Schema(description = "固定 true", example = "true")
		public Boolean status;
	}
}