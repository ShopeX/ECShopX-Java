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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存积分设置请求体（@FlexibleBody(required=false) Map；JSON CT：query 先入（**保留空串**）、body 覆盖；否则仅 body；query type=/setting= 空串显式保留）。
 * type：null → point；已知文案分支 point/official/video/contentCheck（其余值无专属文案）。
 * setting：必填（null/空白串/空对象 → 422「setting 不能为空」）；JSON 对象或等价字符串（非法 JSON → 422「setting 不是合法的 JSON」；其他类型 → 422「setting 须为 JSON 对象」）。
 * setting 键=setting.keyname（固定可证键见获取端点：point_enable/point_max_day/积分键/contentCheck_url 等）；值 String 化（Map/List JSON 序列化；null → 空串）。
 * **contentCheck_url SSRF 守卫**：非空仅允许 https://api.weixin.qq.com（否则 422 专属文案；尾斜杠归一化）。
 * 副作用：逐键 upsert setting 表 + Redis hash ugc_setting:{companyId} + 操作日志（失败忽略）。
 */
@Schema(name = "WsugcPointSettingSaveBody")
public class WsugcPointSettingSaveBodyDoc {

	@Schema(description = "设置类型（null → point；文案分支 point/official/video/contentCheck）", example = "point")
	public Object type;

	@Schema(description = "设置键值对象（JSON 对象或等价字符串；非空；键=keyname）", requiredMode = Schema.RequiredMode.REQUIRED, example = "{\"point_enable\":\"1\",\"point_max_day\":\"100\"}")
	public Object setting;
}
