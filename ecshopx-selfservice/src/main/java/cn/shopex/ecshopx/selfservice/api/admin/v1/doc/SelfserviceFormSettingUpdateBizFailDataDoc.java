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
 * 仅 OpenAPI 文档；更新表单元素配置项业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SelfserviceFormSettingUpdateBizFailData")
public class SelfserviceFormSettingUpdateBizFailDataDoc {

	@Schema(description = "错误文案：请求体不能为空（硬编码）/ tagId不能为空（id 缺失/非数字/≤0，本地化）/ 标签名称不能为空（三字段缺失，本地化复用 tag 键）/"
			+ " company_id 无效（硬编码）/ 未查询到更新数据（查无/UPDATE 0 行，本地化）/ 创建表单配置失败（options 序列化失败，硬编码）",
			example = "未查询到更新数据")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
