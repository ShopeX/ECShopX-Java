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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;

/**
 * 仅 OpenAPI 文档；解绑设计师作品与商品的多行数组形态（根节点为对象数组）。
 * 证据：{@code KujialeDesignerWorksUnbindItemService.normalizeBindings}（:120-142）：
 * 首元素为对象/数组 → 逐元素多行；**空数组 [] → 含一个空对象的单行列表**（行级错误「第1条数据缺少 design_id 或 item_id」）；
 * 标量数组（如 [7,8]）→ 整个数组作为单行（非对象 → 行级错误）。
 */
@Schema(
		name = "KujialeUnbindItemBindingsArray",
		type = "array",
		description = "多行解绑入参（对象数组；空数组 [] 视为一个空行 → 行级错误；标量数组整体视为单行 → 行级错误）")
public class KujialeUnbindItemBindingsArrayDoc extends ArrayList<KujialeUnbindItemBindingDoc> {

	private static final long serialVersionUID = 1L;
}