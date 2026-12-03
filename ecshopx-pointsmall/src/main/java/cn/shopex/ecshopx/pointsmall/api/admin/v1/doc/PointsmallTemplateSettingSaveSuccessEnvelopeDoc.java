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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存模板设置成功信封（**标准 ApiResult**，SettingController.saveTemplateSetting:188）。
 * data 恒 1 键 status（**Long：Redis HSET 返回值——新建 field 1 / 覆盖已有 0**，非布尔）。
 * 副作用：Redis Lua HSET pointsmall_template_setting field=companyId（pc_banner + screen 归一 payload）；
 * 序列化失败/HSET null → IllegalStateException 真实 500；@ShopLog 非 GET 操作员日志。
 * @Activated(routeAlias="pointsmall.template.setting.save")。
 */
@Schema(name = "PointsmallTemplateSettingSaveSuccessEnvelope")
public class PointsmallTemplateSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public PointsmallTemplateSettingSaveDataDoc data;

	@Schema(name = "PointsmallTemplateSettingSaveData")
	public static class PointsmallTemplateSettingSaveDataDoc {

		@Schema(description = "Redis HSET 返回值（Long；新建 field 1，覆盖已有 field 0）", example = "1")
		public Long status;
	}
}