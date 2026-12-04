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
 * 仅 OpenAPI 文档；删除关键字回复请求体（@FlexibleBody(required=false) Map；resolveKeywordReplyField：body 键优先（含 null），否则 query/表单参数 trim）。
 * 仅读取 rule_name（String 化；null → 哈希字段空串）。**无存在性校验**：HDEL 幂等，规则不存在也成功。未知键忽略。
 * 副作用：Redis HDEL autoreply:{sha1(appid+keyword_autoreply_info)} 字段 rule_name。
 */
@Schema(name = "WechatKeywordReplyDeleteBody")
public class WechatKeywordReplyDeleteBodyDoc {

	@Schema(description = "规则名（String 化；null → 字段空串；不存在也成功）", example = "欢迎规则")
	public String rule_name;
}
