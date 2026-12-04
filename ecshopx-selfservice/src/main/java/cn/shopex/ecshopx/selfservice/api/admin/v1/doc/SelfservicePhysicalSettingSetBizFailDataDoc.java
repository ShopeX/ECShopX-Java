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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；配置体测表单业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfservicePhysicalSettingSetBizFailData")
public class SelfservicePhysicalSettingSetBizFailDataDoc {

	@Schema(description = "错误文案：company_id 无效（JWT）/ 请选择表单模板（status 真值但 temp_id 空/\"0\"，Locale 消息）/temp_id 格式不正确 / status 格式不正确 / 体测配置数据无法序列化，请检查参数后重试（JSON 序列化失败，实际难以触发）/模板不存在（status 真值且 temp_id≠0 但当前公司无此模板，Locale 消息；**此时缓存已写入**）",
			example = "请选择表单模板")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
