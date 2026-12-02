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
import java.util.List;

/**
 * 仅 OpenAPI 文档；绑定设计师作品与商品成功响应（KuController.bindDesignerWorksItem）。
 * **裸 Map，无 ApiResult code/msg 包装**：固定 6 键 success/message/success_count/skipped_count/data/errors。
 * 证据：{@code KujialeDesignerWorksBindItemService.bind}——success=errors.isEmpty()；message 固定「绑定完成」
 * （部分/全部失败时仍此文案，HTTP 仍 200）；逐商品：查无或 company_id 不符（ECX-10893 外租户）→ errors「商品不存在: {id}」；
 * 已存在 (item_id,design_id) 关联 → skipped_count++（existsRel 无 company 过滤）；插入 RuntimeException → errors「商品 {id} 绑定失败：{msg}」。
 */
@Schema(name = "KujialeBindItemSuccess", description = "绑定结果（裸 Map 6 键，无 code/msg 包装；HTTP 200）")
public class KujialeBindItemSuccessDoc {

	@Schema(description = "是否全部成功（errors 为空即 true；部分失败 false）", example = "true")
	public Boolean success;

	@Schema(description = "固定文案：绑定完成（部分/全部失败时不变）", example = "绑定完成")
	public String message;

	@Schema(description = "本次新建关联数", example = "1")
	public Integer success_count;

	@Schema(description = "已存在关联跳过数", example = "0")
	public Integer skipped_count;

	@Schema(description = "本次新建的关联行（仅成功插入的）")
	public List<KujialeBindItemRowDoc> data;

	@Schema(description = "逐商品错误文案：商品不存在: {id}（查无或外租户）/ 商品 {id} 绑定失败：{异常消息}", example = "[]")
	public List<String> errors;
}