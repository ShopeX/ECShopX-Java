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


package cn.shopex.ecshopx.thirdparty.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新第三方地图配置参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "ThirdPartyMapSettingSetBizFailData")
public class ThirdPartyMapSettingSetBizFailDataDoc {

	@Schema(description = "错误文案：地图配置类型必填！ / key必填！ / 参数有误（is_default 缺失或非法）/ 未查询到更新数据（计数>0 但回读无行）", example = "参数有误")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
