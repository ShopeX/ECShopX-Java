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
 * 仅 OpenAPI 文档；获取体测表单配置 data（UserDailyRecordPhysicalSettingService.getSettingPhysical）。
 * 数据源为 **Redis 键 settingPhysical:{company_id}**（由「配置体测表单」端点写入，仅 temp_id/status 两键）；
 * 键缺失/空白/非法 JSON/非对象 → 默认 {status:0,temp_id:0}。缓存对象整体透传：status/temp_id 缺失补 0，
 * **其他键若存在亦原样返回**（写入端只写两键，正常仅此二键+条件键 temp_name）。
 * temp_name 条件键：temp_id 为有效正整数且当前公司模板存在时写入（tem_name 经请求语言多语言覆盖）；
 * temp_id 为 0/"0"/空串/false 时**不写入**；非法字符串/非数字类型/模板缺失 → 空串。
 */
@Schema(name = "SelfservicePhysicalSettingGetData")
public class SelfservicePhysicalSettingGetDataDoc {

	@Schema(description = "启用状态（缓存原值，写入端为 Long；缺失补 0；0=未启用，非 0=启用）", example = "1")
	public Long status;

	@Schema(description = "表单模板ID（缓存原值，写入端为 Long；缺失补 0；0=未绑定）", example = "1")
	public Long temp_id;

	@Schema(description = "模板名称（**条件键**：temp_id 有效且模板存在 → 名称（多语言覆盖）；temp_id 非法/模板缺失 → 空串；temp_id 为 0/false 等假值 → 缺失）",
			example = "通用体测表")
	public String temp_name;
}
