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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；设置推广员等级成功信封（**标准 ApiResult**，SettingController.setPromoterGradeConfig:371）。
 * data 恒 1 键 status（Boolean true）。副作用：Redis SET isOpenPromoterGrade:{companyId}（校验前无条件写）
 * + SET promoterGradeConfig:{companyId}（校验通过后写固定形状 JSON，见 GET 文档）；
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="popularize.promoter.config.set")。
 */
@Schema(name = "PopularizePromoterConfigSetSuccessEnvelope")
public class PopularizePromoterConfigSetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public PopularizePromoterConfigSetDataDoc data;

	@Schema(name = "PopularizePromoterConfigSetData")
	public static class PopularizePromoterConfigSetDataDoc {

		@Schema(description = "保存成功，恒 true", example = "true")
		public Boolean status;
	}
}