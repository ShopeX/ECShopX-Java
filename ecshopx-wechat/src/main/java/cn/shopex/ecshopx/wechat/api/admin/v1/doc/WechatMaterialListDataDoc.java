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
 * 仅 OpenAPI 文档；永久素材列表 data（对象恒 2-3 键：item 恒有、item_count 恒有（微信缺失时=元素数）、total_count **条件键**（微信返回才输出））。
 * **pageSize>20（21..50）→ data=[]**；微信返回空/errcode!=0/任何异常 → data=[]（仍 200）。
 * offset=(page-1)*pageSize；type 原样传微信（null → 空串，无枚举校验）。
 */
@Schema(name = "WechatMaterialListData")
public class WechatMaterialListDataDoc {

	@Schema(description = "素材元素数组（微信透传；video 追加 url/desc）")
	public java.util.List<WechatMaterialListItemDoc> item;

	@Schema(description = "素材总数（**条件键**：微信返回 total_count 才输出）", example = "1")
	public Number total_count;

	@Schema(description = "本页条数（微信 item_count，缺失时=元素数）", example = "1")
	public Integer item_count;
}
