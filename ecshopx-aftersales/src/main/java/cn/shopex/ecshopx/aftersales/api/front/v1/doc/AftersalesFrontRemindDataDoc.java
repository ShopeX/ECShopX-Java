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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后提醒 data（Redis aftersalesRemind:{company_id} 存储 Map **putAll 全量透传**，intro/is_open 规范化覆盖）。
 * 固定可证键：intro/is_open（恒写入）+ company_id（setRemind 保存 payload 时写入；历史数据可能缺失）；setRemind 透传保存的其他请求键也可能出现（动态键，证据：setRemind payload=new LinkedHashMap<>(merged)）。
 * is_open 规范化：**仅存储值为字符串 "true" → true**，其他（含布尔 true）→ false；intro 非字符串 → String.valueOf，null → 空串。无值/非法 JSON/空对象 → 仅 {intro:"",is_open:false}。
 */
@Schema(name = "AftersalesFrontRemindData")
public class AftersalesFrontRemindDataDoc {

	@Schema(description = "售后提醒内容（规范化字符串；缺省空串）", example = "支持7天无理由退货")
	public String intro;

	@Schema(description = "是否开启（**仅存储值为字符串 true 才 true**；缺省 false）", example = "false")
	public Boolean is_open;

	@Schema(description = "公司 id（setRemind 保存 payload 时写入的动态透传键；历史数据可能缺失或其他键）", example = "1")
	public Object company_id;
}
