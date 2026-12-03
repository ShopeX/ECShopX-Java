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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取物品批次列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * BatchsController.getBatchsList:304）。data 恒 2 键：list（行数组，见 OneCodeBatchsListRow，10 键）/ total_count（**int**）。
 * 证据：BatchsListService.list:38-63——page<1→1、pageSize>100→100、≤0→10（控制器已校验 1～100）；
 * company_id 过滤 + thing_id 条件（键缺省 → IS NULL；空白/非数字 → =0；数字 → =值）；created DESC；MP 分页。
 * 失败：分页校验 → **真实 422**「获取批次列表出错.」（方法级 resource=PLAIN）；gate Forbidden → HTTP 200 Dingo 403；
 * operator_type 空白 → HTTP 200 嵌入 422；@Activated 失败 → **真实 422**（PLAIN 分支，嵌入码不透出）。
 * 副作用：无（只读）。@Activated(routeAlias="onecode.batchs.lists")。
 */
@Schema(name = "OneCodeBatchsListSuccessEnvelope")
public class OneCodeBatchsListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OneCodeBatchsListDataDoc data;

	/** data（恒 2 键）。证据：BatchsListService.list:59-62。 */
	@Schema(name = "OneCodeBatchsListData")
	public static class OneCodeBatchsListDataDoc {

		@Schema(description = "批次行数组（created DESC；每行恒 10 键；无数据 []）")
		public List<OneCodeBatchsListRowDoc> list;

		@Schema(description = "总数（**int**，(int) result.getTotal()）", example = "100")
		public Integer total_count;
	}
}