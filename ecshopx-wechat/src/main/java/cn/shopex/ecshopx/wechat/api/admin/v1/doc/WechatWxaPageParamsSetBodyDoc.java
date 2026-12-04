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
 * 仅 OpenAPI 文档；保存页面挂件配置请求体（@FlexibleBody(required=false) Map；template_name/page_name/name 取值 query 优先 body String 化覆盖；params body containsKey 优先）。
 * template_name：pc/h5/app 直通否则须模板行（400「小程序模板不存在」）；page_name 空白 → index；name=组件名（可 null）。
 * params：Map 深拷贝 / List → 数字键索引 Map / JSON 字符串（对象/数组；非法或非对象数组 → 400「params 须为 JSON 对象或数组」）；null → {}。
 * 副作用：INSERT weapp_setting（version=v1.0.0/pages_template_id=0/sort_by=0，params 旧序列化格式）+ 回填 id 再 UPDATE。
 */
@Schema(name = "WechatWxaPageParamsSetBody")
public class WechatWxaPageParamsSetBodyDoc {

	@Schema(description = "模板 key（pc/h5/app 直通；否则须模板存在）", requiredMode = Schema.RequiredMode.REQUIRED, example = "yykweishop")
	public String template_name;

	@Schema(description = "页面名（空白 → index）", example = "index")
	public String page_name;

	@Schema(description = "组件名（可 null）", example = "goodsScroll")
	public String name;

	@Schema(description = "挂件参数（Map/List/JSON 对象数组字符串；null → {}；键随组件）", example = "{\"is_open\":true,\"data\":[{\"item_id\":4001}]}")
	public Object params;
}
