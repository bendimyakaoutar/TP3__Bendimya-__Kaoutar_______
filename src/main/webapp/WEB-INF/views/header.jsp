
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Gestion de produits</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 20px;
            background: #ffffff;
            color: #222222;
        }

        body.dark {
            background: #1e1e1e;
            color: #eeeeee;
        }

        body.dark a {
            color: #8ab4f8;
        }

        body.dark input,
        body.dark textarea,
        body.dark button {
            background: #333333;
            color: #ffffff;
            border: 1px solid #666666;
        }
		
		table {
		    width: 100%;
		    border-collapse: collapse;
		    margin-top: 20px;
		    background: white;
		}

		th, td {
		    border: 1px solid #ddd;
		    padding: 12px;
		    text-align: left;
		}

		th {
		    background-color: #343a40;
		    color: white;
		}

		tr:nth-child(even) {
		    background-color: #f2f2f2;
		}

		form {
		    margin: 5px 0;
		}

		button {
		    padding: 7px 12px;
		    cursor: pointer;
		    border-radius: 4px;
		}

		input, select {
		    padding: 8px;
		    margin: 5px;
		}

    </style>
</head>

<body class="${cookie.theme.value eq 'dark' ? 'dark' : ''}">
