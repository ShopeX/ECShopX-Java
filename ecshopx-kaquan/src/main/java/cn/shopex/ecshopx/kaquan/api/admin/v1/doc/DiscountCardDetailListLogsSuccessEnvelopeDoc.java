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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；卡券使用明细成功信封（标准 ApiResult，DiscountCardDetailController.getDiscountCardDetail，
 * is_use 非空且 ≠"0" 分支）。data 固定 {list, total_count}（{@code DiscountCardDetailListService.queryLogsBranch}）；
 * 分页 pageSize 原样使用（无 50/20 钳制；0 → LIMIT 0 空页但 total_count 仍计数）；排序 used_time DESC。
 * 只读查询；x-datapass-block 头/query 非空时 list 行 username/mobile 脱敏。
 */
@Schema(name = "DiscountCardDetailListLogsSuccessEnvelope")
public class DiscountCardDetailListLogsSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "使用明细结果")
	public DiscountCardDetailListLogsDataDoc data;

	@Schema(name = "DiscountCardDetailListLogsData")
	public static class DiscountCardDetailListLogsDataDoc {

		@Schema(description = "使用明细行（13 固定键；无数据时空数组）")
		public List<DiscountCardDetailListLogsRowDoc> list;

		@Schema(description = "过滤后总条数", example = "1")
		public Integer total_count;
	}
}