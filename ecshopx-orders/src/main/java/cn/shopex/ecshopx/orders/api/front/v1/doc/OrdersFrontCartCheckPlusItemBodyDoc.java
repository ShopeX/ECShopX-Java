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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 加价购勾选请求体（@FlexibleBody Map；query 与 body 合并后 **body 同名键覆盖 query**；
 * JSON / form-urlencoded / multipart 三通道等价）。
 * 证据：CartController.checkPlusItem → WxappCheckPlusItemPortImpl.checkPlusItem ——
 * 仅读取 item_id/marketing_id 两键；company_id/user_id 取自 JWT claims（body 传值无效）。
 * item_id 宽松 Long（null/空白/非数字 → 0=取消勾选）；>0 时校验 marketing_gift_items 存在
 * （marketing_id 缺省 → marketing_id IS NULL 行；给定 → 精确匹配；无匹配 → 存 0）。
 * marketing_id 宽松 Long（absent/null/空白 → Redis 键 marketingId 段为空串；非数字 → 存 0 且键段空）。
 */
@Schema(name = "OrdersFrontCartCheckPlusItemBody", description = "加价购勾选入参（query/body 等价合并，body 优先；仅 2 键）")
public class OrdersFrontCartCheckPlusItemBodyDoc {

	@Schema(description = "换购品 SKU ID（宽松 Long；0/空/非数字=取消勾选；>0 须命中 marketing_gift_items 配置，否则按 0 存）", example = "1003")
	public Object item_id;

	@Schema(description = "加价购活动 ID（宽松 Long；缺省 → 匹配 marketing_id IS NULL 的赠品行且 Redis 键活动段为空；非数字 → 按取消处理）", example = "13")
	public Object marketing_id;
}