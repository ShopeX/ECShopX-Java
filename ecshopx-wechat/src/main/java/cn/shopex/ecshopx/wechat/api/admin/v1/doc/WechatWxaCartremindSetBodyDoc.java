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
 * 仅 OpenAPI 文档；购物车提醒保存请求体（@FlexibleBody(required=false) Map；body 非 null 值优先，否则 query/表单参数）。
 * is_open：String.valueOf 后**仅「true」→ 开启**（其余含 1/yes → false）。remind_content：**键必须存在**（query/body 均无 → 422「提醒内容必填」；body 值为 null 同文案）。
 * 开启时内容校验：UTF-8 字节 ≤0 → 嵌入 400「提醒内容必填」；>100 字节：纯 ASCII → 422「提醒内容必填」，含非 ASCII → 嵌入 400「提醒内容长度最大100字符」（**字节数校验，文案称字符**，代码原样）。
 * 副作用：Redis HSET wxaCartremind:{companyId} 字段 {companyId}（{is_open,remind_content} JSON）。
 */
@Schema(name = "WechatWxaCartremindSetBody")
public class WechatWxaCartremindSetBodyDoc {

	@Schema(description = "是否开启（仅字符串化「true」→ true；缺省 false）", example = "true")
	public Object is_open;

	@Schema(description = "提醒内容（键必须存在；开启时 UTF-8 ≤100 字节）", requiredMode = Schema.RequiredMode.REQUIRED, example = "您的购物车还有商品未结算哦")
	public String remind_content;
}
