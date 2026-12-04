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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新页面配置请求体（@FlexibleBody(required=false) Map；id/params body 非 null 值优先，否则 query/表单参数）。
 * id：数字/整数串 → WHERE id=值；null/空白 → **WHERE id IS NULL**（通常 0 行仍成功）；非整数 → -1（0 行仍成功）。
 * params：**serializeLoose 宽松序列化原样存**（null → N;；字符串尝试 JSON 解析；Map/List/标量均可，无格式校验）。
 * 副作用：UPDATE weapp_setting params（company_id+id，**不校验影响行数**）+ id>0 时同步默认语言分表。
 */
@Schema(name = "WechatWxaPageParamsUpdateBody")
public class WechatWxaPageParamsUpdateBodyDoc {

	@Schema(description = "配置行ID（null/空白 → IS NULL 查询；非整数 → -1；0 行仍成功）", example = "501")
	public Object id;

	@Schema(description = "配置参数（任意类型宽松序列化原样存；键随组件）", example = "{\"is_open\":true,\"data\":[{\"item_id\":4001}]}")
	public Object params;
}
