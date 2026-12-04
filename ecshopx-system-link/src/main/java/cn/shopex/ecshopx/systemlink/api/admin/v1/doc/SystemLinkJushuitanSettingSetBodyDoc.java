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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；聚水潭配置保存请求体（**@FlexibleBody(required=false) Map，仅读取 is_open/shop_id 两键**，其余键忽略）。
 * 合并规则：JSON 请求 = 非空 query 单值 + body（**body 覆盖同名 query**）；非 JSON = body（无 body 时 query）。
 * is_open：**仅布尔 true 或字符串 "true"（大小写敏感）判开启**（1/"1"/yes 均 false）；shop_id：Integer.parseInt（非法 → 0）。
 * **保存语义**：读旧缓存 → 覆盖 is_open/shop_id 两键 → 其余旧键（授权 token 等）保留回写。
 * company_id 取 Operator JWT（缺失/非数字 → 401001 包装；0/负数被接受）。
 */
@Schema(name = "SystemLinkJushuitanSettingSetBody")
public class SystemLinkJushuitanSettingSetBodyDoc {

	@Schema(description = "是否开启对接（布尔 true 或字符串 \"true\" → true；其余含缺省 → false）", example = "true")
	public Object is_open;

	@Schema(description = "聚水潭店铺ID（整数解析；缺失/非法 → 0）", example = "12345")
	public Object shop_id;
}
