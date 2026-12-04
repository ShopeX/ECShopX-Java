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


package cn.shopex.ecshopx.wsugc.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；评论列表成功信封（标准 ApiResult）。
 * 过滤：status 整数（非数字忽略）、post_id/post_id[]（可解析 long 去重 IN）、mobile 优先 nickname、content（语言表命中 → comment_id IN 否则 LIKE 转义）。
 * sort 白名单 12 字段（p_order/created/updated/comment_id/post_id/user_id/parent_comment_id/reply_comment_id/reply_user_id/status/enable/likes；大小写不敏感；**无追加次序**）；缺省 p_order asc + created desc。
 * @Activated(routeAlias="ugc.comment.list")；类级 DINGO/DINGO_422；GET 不触发类级 @ShopLog。
 */
@Schema(name = "WsugcCommentListSuccessEnvelope")
public class WsugcCommentListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 3 键 list/pager/total_count）")
	public WsugcCommentListDataDoc data;
}
