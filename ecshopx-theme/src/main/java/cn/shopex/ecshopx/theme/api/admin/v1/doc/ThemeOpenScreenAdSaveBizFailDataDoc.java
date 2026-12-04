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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开屏广告保存业务/参数失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThemeOpenScreenAdSaveBizFailData")
public class ThemeOpenScreenAdSaveBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 请上传广告素材 / 请选择是否启用 / 请选择曝光时间 / 请设置秒数 / 请选择展示开始时间 / 请选择展示结束时间 / 操作失败（material_type/is_jump 非法、ad_url 序列化失败、INSERT/UPDATE 失败）",
			example = "请上传广告素材")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
