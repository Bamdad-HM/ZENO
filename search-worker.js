
export default {
  async fetch(request, env) {
    const corsHeaders = {
      "Access-Control-Allow-Origin": "*",
      "Access-Control-Allow-Methods": "GET, OPTIONS",
      "Access-Control-Allow-Headers": "Content-Type"
    };

    if (request.method === "OPTIONS") {
      return new Response(null, {
        headers: corsHeaders
      });
    }

    if (request.method !== "GET") {
      return Response.json(
        { error: "Method not allowed" },
        { status: 405, headers: corsHeaders }
      );
    }

    const url = new URL(request.url);
    const query = (url.searchParams.get("q") || "").trim();

    if (!query || query.length > 200) {
      return Response.json(
        { error: "Invalid search query" },
        { status: 400, headers: corsHeaders }
      );
    }

    if (!env.TAVILY_API_KEY) {
      return Response.json(
        { error: "Search service is not configured" },
        { status: 500, headers: corsHeaders }
      );
    }

    try {
      const response = await fetch(
        "https://api.tavily.com/search",
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json"
          },
          body: JSON.stringify({
            api_key: env.TAVILY_API_KEY,
            query: query,
            search_depth: "basic",
            max_results: 8,
            include_answer: false
          })
        }
      );

      if (!response.ok) {
        return Response.json(
          { error: "Search provider error" },
          { status: 502, headers: corsHeaders }
        );
      }

      const data = await response.json();

      const results = (data.results || []).map(item => ({
        title: item.title || "",
        url: item.url || "",
        content: item.content || "",
        score: item.score ?? 0
      }));

      return Response.json(
        {
          engine: "ZENO",
          query: query,
          results: results
        },
        { headers: corsHeaders }
      );

    } catch (error) {
      return Response.json(
        { error: "Search temporarily unavailable" },
        { status: 500, headers: corsHeaders }
      );
    }
  }
};
