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

package cn.shopex.ecshopx.members.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；标签下用户列表成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * WechatFansController.getWxFansOfTag）。data 恒 2 键：total_count（int）/ list（行数组，见 WechatFansOfTagRow，18 键）。
 * 证据：{@code WechatFansListService.getWxFansOfTag}（:135-156）——tag_id 非数字 → {total_count:0,list:[]}；
 * loadSubscribedFansPageByNumericTagId（:158-191）：绑定 open_id 集合 + **强制 subscribed=true** + company/appid 过滤；created DESC；分页。
 * 控制器：tag_id null/blank/"0" → 嵌入 411「tag_id必填！」；page/pageSize 非数字回落缺省。
 * 本方法无其它 BadRequest/Resource 路径；DB 异常未捕获 → 真实 500。副作用：无（只读）。
 * @Activated(routeAlias="wxTags.fans")。
 */
@Schema(name = "WechatFansOfTagSuccessEnvelope")
public class WechatFansOfTagSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public WechatFansOfTagDataDoc data;

	/** data（恒 2 键）。证据：WechatFansListService.getWxFansOfTag:152-155。 */
	@Schema(name = "WechatFansOfTagData")
	public static class WechatFansOfTagDataDoc {

		@Schema(description = "总数（int）", example = "100")
		public Integer total_count;

		@Schema(description = "粉丝行数组（created DESC；每行 18 键；tag_id 非数字/无数据 []）")
		public List<WechatFansOfTagRowDoc> list;
	}
}