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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 保存浏览成功信封（标准 ApiResult，front MembersController.saveBrowseHistory）。
 * 证据：{@code MemberBrowseHistorySaveService.saveBrowseHistory}——data 恒 1 键 status（Boolean）。
 * true=已记录（同商品历史行 updated 刷新，或新插入）；false=未记录（item_id 宽松归 0 / 商品主键未命中 /
 * 更新影响 0 行 / 插入或更新 RuntimeException 吞掉）。**软失败恒 200，无 msg 键**。
 * 副作用：member_browse_history 插入或 updated 刷新；Redis 计数 memberHistory:c:{cid}:u:{uid}:sum
 * INCR（≤1 时按 DB 计数回填；Redis 异常仅 debug 日志不阻断）。
 */
@Schema(name = "MembersFrontBrowseHistorySaveSuccessEnvelope")
public class MembersFrontBrowseHistorySaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，固定 200（未记录软失败也为 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public MembersFrontBrowseHistorySaveDataDoc data;

	@Schema(name = "MembersFrontBrowseHistorySaveData")
	public static class MembersFrontBrowseHistorySaveDataDoc {

		@Schema(description = "true=已记录（新建或刷新 updated）；false=未记录（item_id 归 0/商品不存在/写库失败被吞）", example = "true")
		public Boolean status;
	}
}
